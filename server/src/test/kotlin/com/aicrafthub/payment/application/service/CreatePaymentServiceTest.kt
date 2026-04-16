package com.aicrafthub.payment.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.payment.application.dto.shared.CreatePaymentCommand
import com.aicrafthub.payment.application.port.outbound.SkillInfoPort
import com.aicrafthub.payment.application.port.outbound.payment.OrderRepository
import com.aicrafthub.payment.application.port.outbound.purchase.PurchaseRepository
import com.aicrafthub.payment.application.service.payment.CreatePaymentService
import com.aicrafthub.payment.domain.exception.purchase.AlreadyPurchasedException
import com.aicrafthub.payment.domain.exception.purchase.SelfPurchaseNotAllowedException
import com.aicrafthub.payment.domain.model.payment.PaymentStatus
import com.aicrafthub.payment.domain.model.payment.Transaction
import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.OrderId
import com.aicrafthub.payment.domain.model.shared.PaymentErrorCode
import com.aicrafthub.payment.domain.model.shared.TransactionId
import com.aicrafthub.payment.domain.service.PaymentDomainService
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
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
@DisplayName("CreatePaymentService")
class CreatePaymentServiceTest {
    private val orderRepository = mockk<OrderRepository>()
    private val purchaseRepository = mockk<PurchaseRepository>()
    private val skillInfoPort = mockk<SkillInfoPort>()
    private val paymentDomainService = PaymentDomainService()
    private lateinit var service: CreatePaymentService

    private val buyerId = UUID.randomUUID()
    private val sellerId = UUID.randomUUID()
    private val skillId = UUID.randomUUID()
    private val price = BigDecimal("9900")

    @BeforeEach
    fun setUp() {
        service = CreatePaymentService(orderRepository, purchaseRepository, skillInfoPort, paymentDomainService)
    }

    @Nested
    @DisplayName("정상 주문 생성")
    inner class CreateOrderSuccess {
        @Test
        fun `should_createOrder_when_validRequest`() {
            val command = createTestCommand(skillId = skillId, amount = price)
            val transactionSlot = slot<Transaction>()

            every { skillInfoPort.getSkillPrice(skillId) } returns price
            every { skillInfoPort.getSkillAuthorId(skillId) } returns sellerId
            every { purchaseRepository.existsByBuyerIdAndSkillId(buyerId, skillId) } returns false
            every { orderRepository.save(capture(transactionSlot)) } answers { transactionSlot.captured }

            val result = service.create(command, buyerId)

            assertEquals(buyerId, result.buyerId)
            assertEquals(skillId, result.skillId)
            assertEquals(price, result.amount)
            assertEquals(PaymentStatus.PENDING.name, result.status)
            verify { orderRepository.save(any()) }
        }
    }

    @Nested
    @DisplayName("구매 불가 케이스")
    inner class PurchaseNotAllowed {
        @Test
        fun `should_throw_when_alreadyPurchased`() {
            val command = createTestCommand(skillId = skillId, amount = price)

            every { skillInfoPort.getSkillPrice(skillId) } returns price
            every { skillInfoPort.getSkillAuthorId(skillId) } returns sellerId
            every { purchaseRepository.existsByBuyerIdAndSkillId(buyerId, skillId) } returns true

            assertThrows<AlreadyPurchasedException> { service.create(command, buyerId) }
        }

        @Test
        fun `should_throw_when_freeSkill`() {
            // 무료 스킬은 getSkillPrice가 null을 반환한다
            val command = createTestCommand(skillId = skillId, amount = BigDecimal.ZERO)

            every { skillInfoPort.getSkillPrice(skillId) } returns null

            val ex = assertThrows<BusinessException> { service.create(command, buyerId) }
            assertEquals(PaymentErrorCode.SKILL_NOT_PURCHASABLE, ex.errorCode)
        }

        @Test
        fun `should_throw_when_ownSkill`() {
            // buyerId == sellerId 일 때 자기 스킬 구매 시도
            val command = createTestCommand(skillId = skillId, amount = price)

            every { skillInfoPort.getSkillPrice(skillId) } returns price
            every { skillInfoPort.getSkillAuthorId(skillId) } returns buyerId

            assertThrows<SelfPurchaseNotAllowedException> { service.create(command, buyerId) }
        }

        @Test
        fun `should_throw_when_priceMismatch`() {
            val command = createTestCommand(skillId = skillId, amount = BigDecimal("5000"))

            every { skillInfoPort.getSkillPrice(skillId) } returns price

            val ex = assertThrows<BusinessException> { service.create(command, buyerId) }
            assertEquals(PaymentErrorCode.PRICE_MISMATCH, ex.errorCode)
        }
    }

    // --- 테스트 데이터 헬퍼 ---

    private fun createTestCommand(
        skillId: UUID = this.skillId,
        amount: BigDecimal = price,
    ): CreatePaymentCommand = CreatePaymentCommand(skillId = skillId, amount = amount)

    private fun createTestTransaction(
        buyerId: UUID = this.buyerId,
        skillId: UUID = this.skillId,
        amount: Money = Money.of(price),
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
}
