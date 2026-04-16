package com.aicrafthub.payment.application.service

import com.aicrafthub.payment.application.port.outbound.settlement.SettlementPagedResult
import com.aicrafthub.payment.application.port.outbound.settlement.SettlementRepository
import com.aicrafthub.payment.application.service.settlement.GetSettlementsService
import com.aicrafthub.payment.domain.model.settlement.SettlementRecord
import com.aicrafthub.payment.domain.model.settlement.SettlementStatus
import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.TransactionId
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("GetSettlementsService")
class GetSettlementsServiceTest {
    private val settlementRepository = mockk<SettlementRepository>()
    private lateinit var service: GetSettlementsService

    private val sellerId = UUID.randomUUID()
    private val sellAmount = BigDecimal("9900")

    @BeforeEach
    fun setUp() {
        service = GetSettlementsService(settlementRepository)
    }

    @Nested
    @DisplayName("정산 내역 목록 조회")
    inner class GetBySellerId {
        @Test
        fun `should_returnSettlementList_when_hasSettlements`() {
            val settlement = createTestSettlement(sellerId = sellerId, sellAmount = sellAmount)
            val pagedResult =
                SettlementPagedResult(
                    items = listOf(settlement),
                    totalElements = 1L,
                    totalPages = 1,
                )

            every { settlementRepository.findBySellerId(sellerId, 0, 20) } returns pagedResult

            val result = service.getBySellerId(sellerId, 0, 20)

            assertEquals(1, result.items.size)
            assertEquals(sellerId, result.items[0].sellerId)
            assertEquals(1L, result.totalElements)
        }

        @Test
        fun `should_returnEmptyList_when_noSettlements`() {
            val pagedResult =
                SettlementPagedResult(
                    items = emptyList(),
                    totalElements = 0L,
                    totalPages = 0,
                )

            every { settlementRepository.findBySellerId(sellerId, 0, 20) } returns pagedResult

            val result = service.getBySellerId(sellerId, 0, 20)

            assertTrue(result.items.isEmpty())
            assertEquals(0L, result.totalElements)
        }

        @Test
        fun `should_calculateFeeCorrectly_when_platformFeeApplied`() {
            // 플랫폼 수수료 15% 적용 후 순수익 계산 검증
            // 9900원 판매 → 수수료 1485원 (반올림) → 순수익 8415원
            val settlement = createTestSettlement(sellerId = sellerId, sellAmount = sellAmount)
            val pagedResult =
                SettlementPagedResult(
                    items = listOf(settlement),
                    totalElements = 1L,
                    totalPages = 1,
                )

            every { settlementRepository.findBySellerId(sellerId, 0, 20) } returns pagedResult

            val result = service.getBySellerId(sellerId, 0, 20)

            val item = result.items[0]
            val expectedFee = BigDecimal("1485")
            val expectedNet = BigDecimal("8415")
            assertEquals(sellAmount, item.sellAmount)
            assertEquals(expectedFee, item.feeAmount)
            assertEquals(expectedNet, item.netAmount)
        }
    }

    // --- 테스트 데이터 헬퍼 ---

    private fun createTestSettlement(
        sellerId: UUID = this.sellerId,
        sellAmount: BigDecimal = this.sellAmount,
        status: SettlementStatus = SettlementStatus.PENDING,
    ): SettlementRecord =
        SettlementRecord
            .create(
                sellerId = sellerId,
                orderId = TransactionId.generate(),
                sellAmount = Money.of(sellAmount),
            ).let { record ->
                // SettlementId는 generate()가 0L을 반환하므로 그대로 사용
                record
            }
}
