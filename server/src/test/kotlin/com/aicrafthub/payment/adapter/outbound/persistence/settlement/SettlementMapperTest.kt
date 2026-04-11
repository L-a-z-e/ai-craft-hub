package com.aicrafthub.payment.adapter.outbound.persistence.settlement

import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.settlement.SettlementId
import com.aicrafthub.payment.domain.model.settlement.SettlementRecord
import com.aicrafthub.payment.domain.model.settlement.SettlementStatus
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SettlementMapper Round-trip")
class SettlementMapperTest {
    private val mapper = SettlementMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val internalId = 44L
        val sellerPublicId = UUID.randomUUID()
        val sellerInternalId = 16L
        val orderPublicId = UUID.randomUUID()
        val orderInternalId = 36L
        val settledAt = Instant.now().minusSeconds(86400)
        val now = Instant.now()

        val original =
            SettlementRecord(
                id = SettlementId(internalId),
                sellerId = sellerPublicId,
                orderId = TransactionId(orderPublicId),
                sellAmount = Money(BigDecimal("9900.0000")),
                feeAmount = Money(BigDecimal("1485.0000")),
                netAmount = Money(BigDecimal("8415.0000")),
                currency = "KRW",
                status = SettlementStatus.COMPLETED,
                settledAt = settledAt,
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (external IDs 주입)
        val entity =
            with(mapper) {
                original.toJpaEntity(
                    sellerInternalId = sellerInternalId,
                    orderInternalId = orderInternalId,
                )
            }

        // entity → domain (external public IDs 주입)
        val result =
            with(mapper) {
                entity.toDomain(
                    sellerPublicId = sellerPublicId,
                    orderPublicId = orderPublicId,
                )
            }

        assertEquals(original.id, result.id)
        assertEquals(original.sellerId, result.sellerId)
        assertEquals(original.orderId, result.orderId)
        assertEquals(original.sellAmount, result.sellAmount)
        assertEquals(original.feeAmount, result.feeAmount)
        assertEquals(original.netAmount, result.netAmount)
        assertEquals(original.currency, result.currency)
        assertEquals(original.status, result.status)
        assertEquals(original.settledAt, result.settledAt)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }

    @Test
    fun `should_preserveAllSettlementStatuses_when_roundTrip`() {
        val sellerPublicId = UUID.randomUUID()
        val orderPublicId = UUID.randomUUID()
        val now = Instant.now()

        SettlementStatus.entries.forEach { status ->
            val original =
                SettlementRecord(
                    id = SettlementId(1L),
                    sellerId = sellerPublicId,
                    orderId = TransactionId(orderPublicId),
                    sellAmount = Money(BigDecimal("10000")),
                    feeAmount = Money(BigDecimal("1500")),
                    netAmount = Money(BigDecimal("8500")),
                    currency = "KRW",
                    status = status,
                    settledAt = null,
                    createdAt = now,
                    updatedAt = now,
                )

            val entity = with(mapper) { original.toJpaEntity(sellerInternalId = 1L, orderInternalId = 1L) }
            val result =
                with(mapper) { entity.toDomain(sellerPublicId = sellerPublicId, orderPublicId = orderPublicId) }

            assertEquals(status, result.status, "SettlementStatus $status 보존 실패")
        }
    }
}
