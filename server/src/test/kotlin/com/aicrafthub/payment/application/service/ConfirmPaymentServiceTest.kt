package com.aicrafthub.payment.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.payment.application.dto.shared.ConfirmPaymentCommand
import com.aicrafthub.payment.application.port.outbound.SkillInfoPort
import com.aicrafthub.payment.application.port.outbound.payment.OrderRepository
import com.aicrafthub.payment.application.port.outbound.payment.PGConfirmResult
import com.aicrafthub.payment.application.port.outbound.payment.PGPort
import com.aicrafthub.payment.application.port.outbound.payment.PaymentOrderRepository
import com.aicrafthub.payment.application.port.outbound.purchase.PurchaseRepository
import com.aicrafthub.payment.application.port.outbound.settlement.SettlementRepository
import com.aicrafthub.payment.application.service.payment.ConfirmPaymentService
import com.aicrafthub.payment.domain.exception.payment.PaymentAlreadyConfirmedException
import com.aicrafthub.payment.domain.exception.payment.PaymentConfirmationFailedException
import com.aicrafthub.payment.domain.exception.payment.TransactionNotFoundException
import com.aicrafthub.payment.domain.model.payment.PaymentStatus
import com.aicrafthub.payment.domain.model.payment.Transaction
import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.OrderId
import com.aicrafthub.payment.domain.model.shared.TransactionId
import com.aicrafthub.payment.domain.service.PaymentDomainService
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.context.ApplicationEventPublisher
import java.math.BigDecimal
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("ConfirmPaymentService")
class ConfirmPaymentServiceTest {
    private val orderRepository = mockk<OrderRepository>()
    private val paymentOrderRepository = mockk<PaymentOrderRepository>()
    private val purchaseRepository = mockk<PurchaseRepository>()
    private val settlementRepository = mockk<SettlementRepository>()
    private val pgPort = mockk<PGPort>()
    private val skillInfoPort = mockk<SkillInfoPort>()
    private val paymentDomainService = PaymentDomainService()
    private val eventPublisher = mockk<ApplicationEventPublisher>()
    private lateinit var service: ConfirmPaymentService

    private val buyerId = UUID.randomUUID()
    private val sellerId = UUID.randomUUID()
    private val skillId = UUID.randomUUID()
    private val amount = BigDecimal("9900")
    private val paymentKey = "test-payment-key"

    @BeforeEach
    fun setUp() {
        service =
            ConfirmPaymentService(
                orderRepository = orderRepository,
                paymentOrderRepository = paymentOrderRepository,
                purchaseRepository = purchaseRepository,
                settlementRepository = settlementRepository,
                pgPort = pgPort,
                skillInfoPort = skillInfoPort,
                paymentDomainService = paymentDomainService,
                eventPublisher = eventPublisher,
            )
    }

    @Nested
    @DisplayName("정상 결제 승인")
    inner class ConfirmSuccess {
        @Test
        fun `should_confirmPayment_when_validRequest`() {
            val transaction = createTestTransaction(status = PaymentStatus.PENDING)
            val command = createTestCommand(orderId = transaction.orderId.value)

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns transaction
            every { orderRepository.save(any()) } answers { firstArg() }
            every {
                pgPort.confirmPayment(
                    paymentKey = command.paymentKey,
                    orderId = command.orderId,
                    amount = command.amount,
                )
            } returns createSuccessPGResult()
            every { paymentOrderRepository.save(any()) } answers { firstArg() }
            every { purchaseRepository.save(any()) } answers { firstArg() }
            every { skillInfoPort.getSkillAuthorId(skillId) } returns sellerId
            every { settlementRepository.save(any()) } answers { firstArg() }
            every { skillInfoPort.getSkillTitle(skillId) } returns "테스트 스킬"
            every { eventPublisher.publishEvent(any<Any>()) } just runs

            val result = service.confirm(command, buyerId)

            assertEquals(PaymentStatus.CONFIRMED.name, result.status)
            verify { orderRepository.save(match { it.status == PaymentStatus.CONFIRMED }) }
            verify { paymentOrderRepository.save(any()) }
            verify { purchaseRepository.save(any()) }
            verify { settlementRepository.save(any()) }
            verify { eventPublisher.publishEvent(any<Any>()) }
        }
    }

    @Nested
    @DisplayName("결제 승인 실패 케이스")
    inner class ConfirmFailure {
        @Test
        fun `should_throw_when_amountMismatch`() {
            val transaction =
                createTestTransaction(
                    amount = Money.of(BigDecimal("9900")),
                    status = PaymentStatus.PENDING,
                )
            // 클라이언트가 다른 금액을 전달
            val command = createTestCommand(orderId = transaction.orderId.value, amount = BigDecimal("5000"))

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns transaction

            assertThrows<PaymentConfirmationFailedException> { service.confirm(command, buyerId) }
        }

        @Test
        fun `should_throw_when_orderNotFound`() {
            val command = createTestCommand(orderId = "ORDER-${UUID.randomUUID()}")

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns null

            assertThrows<TransactionNotFoundException> { service.confirm(command, buyerId) }
        }

        @Test
        fun `should_throw_when_alreadyConfirmed`() {
            val transaction = createTestTransaction(status = PaymentStatus.CONFIRMED)
            val command = createTestCommand(orderId = transaction.orderId.value)

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns transaction

            assertThrows<PaymentAlreadyConfirmedException> { service.confirm(command, buyerId) }
        }

        @Test
        fun `should_throw_when_notOrderOwner`() {
            val otherBuyerId = UUID.randomUUID()
            val transaction = createTestTransaction(buyerId = otherBuyerId, status = PaymentStatus.PENDING)
            val command = createTestCommand(orderId = transaction.orderId.value)

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns transaction

            val ex = assertThrows<BusinessException> { service.confirm(command, buyerId) }
            assertEquals(com.aicrafthub.common.domain.model.CommonErrorCode.ACCESS_DENIED, ex.errorCode)
        }
    }

    // --- 테스트 데이터 헬퍼 ---

    private fun createTestTransaction(
        buyerId: UUID = this.buyerId,
        skillId: UUID = this.skillId,
        amount: Money = Money.of(this.amount),
        status: PaymentStatus = PaymentStatus.PENDING,
    ): Transaction =
        Transaction(
            id = TransactionId.generate(),
            buyerId = buyerId,
            skillId = skillId,
            orderId = OrderId.generate(),
            amount = amount,
            status = status,
        )

    private fun createTestCommand(
        orderId: String = "ORDER-${UUID.randomUUID()}",
        paymentKey: String = this.paymentKey,
        amount: BigDecimal = this.amount,
    ): ConfirmPaymentCommand = ConfirmPaymentCommand(orderId = orderId, paymentKey = paymentKey, amount = amount)

    private fun createSuccessPGResult(): PGConfirmResult =
        PGConfirmResult(
            paymentKey = paymentKey,
            orderId = "ORDER-test",
            status = "DONE",
            method = "CARD",
            rawResponse = """{"status":"DONE"}""",
            success = true,
            failureMessage = null,
        )
}
