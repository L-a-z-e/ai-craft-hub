package com.aicrafthub.payment.application.service

import com.aicrafthub.payment.application.port.outbound.SkillInfoPort
import com.aicrafthub.payment.application.port.outbound.purchase.PurchasePagedResult
import com.aicrafthub.payment.application.port.outbound.purchase.PurchaseRepository
import com.aicrafthub.payment.application.service.purchase.GetPurchasesService
import com.aicrafthub.payment.domain.model.purchase.Purchase
import com.aicrafthub.payment.domain.model.purchase.PurchaseId
import com.aicrafthub.payment.domain.model.shared.TransactionId
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("GetPurchasesService")
class GetPurchasesServiceTest {
    private val purchaseRepository = mockk<PurchaseRepository>()
    private val skillInfoPort = mockk<SkillInfoPort>()
    private lateinit var service: GetPurchasesService

    private val buyerId = UUID.randomUUID()
    private val skillId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service = GetPurchasesService(purchaseRepository, skillInfoPort)
    }

    @Nested
    @DisplayName("구매 내역 목록 조회")
    inner class GetByBuyerId {
        @Test
        fun `should_returnPurchaseList_when_hasPurchases`() {
            val purchase = createTestPurchase(buyerId = buyerId, skillId = skillId)
            val skillTitle = "테스트 스킬"
            val pagedResult =
                PurchasePagedResult(
                    items = listOf(purchase),
                    totalElements = 1L,
                    totalPages = 1,
                )

            every { purchaseRepository.findByBuyerId(buyerId, 0, 20) } returns pagedResult
            every { skillInfoPort.getSkillTitles(setOf(skillId)) } returns mapOf(skillId to skillTitle)

            val result = service.getByBuyerId(buyerId, 0, 20)

            assertEquals(1, result.items.size)
            assertEquals(buyerId, result.items[0].buyerId)
            assertEquals(skillId, result.items[0].skillId)
            assertEquals(skillTitle, result.items[0].skillTitle)
            assertEquals(1L, result.totalElements)
            // N+1 방지: skillInfoPort가 IN 쿼리로 1회 호출되었는지 검증
            verify(exactly = 1) { skillInfoPort.getSkillTitles(any()) }
        }

        @Test
        fun `should_returnEmptyList_when_noPurchases`() {
            val pagedResult =
                PurchasePagedResult(
                    items = emptyList(),
                    totalElements = 0L,
                    totalPages = 0,
                )

            every { purchaseRepository.findByBuyerId(buyerId, 0, 20) } returns pagedResult
            every { skillInfoPort.getSkillTitles(emptySet()) } returns emptyMap()

            val result = service.getByBuyerId(buyerId, 0, 20)

            assertTrue(result.items.isEmpty())
            assertEquals(0L, result.totalElements)
        }

        @Test
        fun `should_returnNullTitle_when_skillTitleNotFound`() {
            // 스킬이 삭제되었거나 조회 불가한 경우 title이 null로 처리됨
            val purchase = createTestPurchase(buyerId = buyerId, skillId = skillId)
            val pagedResult =
                PurchasePagedResult(
                    items = listOf(purchase),
                    totalElements = 1L,
                    totalPages = 1,
                )

            every { purchaseRepository.findByBuyerId(buyerId, 0, 20) } returns pagedResult
            every { skillInfoPort.getSkillTitles(setOf(skillId)) } returns emptyMap()

            val result = service.getByBuyerId(buyerId, 0, 20)

            assertEquals(1, result.items.size)
            assertNull(result.items[0].skillTitle)
        }
    }

    @Nested
    @DisplayName("스킬 접근 권한 확인")
    inner class HasAccess {
        @Test
        fun `should_returnTrue_when_purchaseExists`() {
            every { purchaseRepository.existsByBuyerIdAndSkillId(buyerId, skillId) } returns true

            val result = service.hasAccess(buyerId, skillId)

            assertTrue(result)
        }

        @Test
        fun `should_returnFalse_when_purchaseNotExists`() {
            every { purchaseRepository.existsByBuyerIdAndSkillId(buyerId, skillId) } returns false

            val result = service.hasAccess(buyerId, skillId)

            assertFalse(result)
        }
    }

    // --- 테스트 데이터 헬퍼 ---

    private fun createTestPurchase(
        buyerId: UUID = this.buyerId,
        skillId: UUID = this.skillId,
    ): Purchase =
        Purchase(
            id = PurchaseId.generate(),
            buyerId = buyerId,
            skillId = skillId,
            orderId = TransactionId.generate(),
        )
}
