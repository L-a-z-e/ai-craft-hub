package com.aicrafthub.payment.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.payment.application.dto.shared.RefundCommand
import com.aicrafthub.payment.application.port.outbound.payment.OrderRepository
import com.aicrafthub.payment.application.port.outbound.payment.PGCancelResult
import com.aicrafthub.payment.application.port.outbound.payment.PGPort
import com.aicrafthub.payment.application.port.outbound.payment.PaymentOrderRepository
import com.aicrafthub.payment.application.port.outbound.purchase.PurchaseRepository
import com.aicrafthub.payment.application.service.payment.RefundService
import com.aicrafthub.payment.domain.exception.payment.RefundNotAllowedException
import com.aicrafthub.payment.domain.exception.payment.TransactionNotFoundException
import com.aicrafthub.payment.domain.model.payment.PaymentRecord
import com.aicrafthub.payment.domain.model.payment.PaymentRecordId
import com.aicrafthub.payment.domain.model.payment.PaymentStatus
import com.aicrafthub.payment.domain.model.payment.Transaction
import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.OrderId
import com.aicrafthub.payment.domain.model.shared.TransactionId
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
import java.math.BigDecimal
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("RefundService")
class RefundServiceTest {
    private val orderRepository = mockk<OrderRepository>()
    private val paymentOrderRepository = mockk<PaymentOrderRepository>()
    private val purchaseRepository = mockk<PurchaseRepository>()
    private val pgPort = mockk<PGPort>()
    private lateinit var service: RefundService

    private val buyerId = UUID.randomUUID()
    private val skillId = UUID.randomUUID()
    private val paymentKey = "test-payment-key"

    @BeforeEach
    fun setUp() {
        service = RefundService(orderRepository, paymentOrderRepository, purchaseRepository, pgPort)
    }

    @Nested
    @DisplayName("정상 환불")
    inner class RefundSuccess {
        @Test
        fun `should_refund_when_validRequest`() {
            val transaction = createTestTransaction(status = PaymentStatus.CONFIRMED)
            val paymentRecord = createTestPaymentRecord(orderId = transaction.id)
            val command = createTestCommand(orderId = transaction.orderId.value)

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns transaction
            every { paymentOrderRepository.findByOrderId(transaction.id) } returns paymentRecord
            every {
                pgPort.cancelPayment(paymentKey = paymentKey, reason = command.reason)
            } returns createSuccessCancelResult()
            every { orderRepository.save(any()) } answers { firstArg() }
            every { purchaseRepository.deleteByBuyerIdAndSkillId(buyerId, skillId) } just runs

            val result = service.refund(command, buyerId)

            assertEquals(PaymentStatus.REFUNDED.name, result.status)
            verify { orderRepository.save(match { it.status == PaymentStatus.REFUNDED }) }
            verify { purchaseRepository.deleteByBuyerIdAndSkillId(buyerId, skillId) }
        }
    }

    @Nested
    @DisplayName("환불 불가 케이스")
    inner class RefundFailure {
        @Test
        fun `should_throw_when_notPurchaser`() {
            val otherBuyerId = UUID.randomUUID()
            val transaction = createTestTransaction(buyerId = otherBuyerId, status = PaymentStatus.CONFIRMED)
            val command = createTestCommand(orderId = transaction.orderId.value)

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns transaction

            val ex = assertThrows<BusinessException> { service.refund(command, buyerId) }
            assertEquals(CommonErrorCode.ACCESS_DENIED, ex.errorCode)
        }

        @Test
        fun `should_throw_when_alreadyRefunded`() {
            val transaction = createTestTransaction(status = PaymentStatus.REFUNDED)
            val command = createTestCommand(orderId = transaction.orderId.value)

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns transaction

            assertThrows<RefundNotAllowedException> { service.refund(command, buyerId) }
        }

        @Test
        fun `should_throw_when_orderNotFound`() {
            val command = createTestCommand(orderId = "ORDER-${UUID.randomUUID()}")

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns null

            assertThrows<TransactionNotFoundException> { service.refund(command, buyerId) }
        }

        @Test
        fun `should_throw_when_pendingOrder`() {
            // PENDING 상태는 canRefund() == false
            val transaction = createTestTransaction(status = PaymentStatus.PENDING)
            val command = createTestCommand(orderId = transaction.orderId.value)

            every { orderRepository.findByOrderId(OrderId(command.orderId)) } returns transaction

            assertThrows<RefundNotAllowedException> { service.refund(command, buyerId) }
        }
    }

    // --- 테스트 데이터 헬퍼 ---

    private fun createTestTransaction(
        buyerId: UUID = this.buyerId,
        skillId: UUID = this.skillId,
        amount: Money = Money.of(BigDecimal("9900")),
        status: PaymentStatus = PaymentStatus.CONFIRMED,
    ): Transaction =
        Transaction(
            id = TransactionId.generate(),
            buyerId = buyerId,
            skillId = skillId,
            orderId = OrderId.generate(),
            amount = amount,
            status = status,
        )

    private fun createTestPaymentRecord(
        orderId: TransactionId,
        paymentKey: String = this.paymentKey,
    ): PaymentRecord =
        PaymentRecord(
            id = PaymentRecordId.generate(),
            orderId = orderId,
            paymentKey = paymentKey,
        )

    private fun createTestCommand(
        orderId: String = "ORDER-${UUID.randomUUID()}",
        reason: String? = "테스트 환불",
    ): RefundCommand = RefundCommand(orderId = orderId, reason = reason)

    private fun createSuccessCancelResult(): PGCancelResult =
        PGCancelResult(
            paymentKey = paymentKey,
            status = "CANCELLED",
            success = true,
            failureMessage = null,
        )
}
