package com.aicrafthub.payment.adapter.outbound.persistence.payment

import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.OrderId
import com.aicrafthub.payment.domain.model.payment.PaymentStatus
import com.aicrafthub.payment.domain.model.payment.Transaction
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("OrderMapper Round-trip")
class OrderMapperTest {
    private val mapper = OrderMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val buyerPublicId = UUID.randomUUID()
        val buyerInternalId = 11L
        val skillPublicId = UUID.randomUUID()
        val skillInternalId = 22L
        val now = Instant.now()

        val original =
            Transaction(
                id = TransactionId(publicId),
                internalId = 99L,
                buyerId = buyerPublicId,
                skillId = skillPublicId,
                orderId = OrderId("pg-order-abc123"),
                amount = Money(BigDecimal("9900.0000")),
                status = PaymentStatus.CONFIRMED,
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (external IDs 주입)
        val entity =
            with(mapper) {
                original.toJpaEntity(
                    buyerInternalId = buyerInternalId,
                    skillInternalId = skillInternalId,
                )
            }

        // entity → domain (external public IDs 주입)
        val result =
            with(mapper) {
                entity.toDomain(
                    buyerPublicId = buyerPublicId,
                    skillPublicId = skillPublicId,
                )
            }

        assertEquals(original.id, result.id)
        assertEquals(original.internalId, result.internalId)
        assertEquals(original.buyerId, result.buyerId)
        assertEquals(original.skillId, result.skillId)
        assertEquals(original.orderId, result.orderId)
        assertEquals(original.amount, result.amount)
        assertEquals(original.status, result.status)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }

    @Test
    fun `should_preserveAllPaymentStatuses_when_roundTrip`() {
        val buyerPublicId = UUID.randomUUID()
        val skillPublicId = UUID.randomUUID()
        val now = Instant.now()

        PaymentStatus.entries.forEach { status ->
            val original =
                Transaction(
                    id = TransactionId(UUID.randomUUID()),
                    internalId = 1L,
                    buyerId = buyerPublicId,
                    skillId = skillPublicId,
                    orderId = OrderId("order-$status"),
                    amount = Money(BigDecimal("5000.0000")),
                    status = status,
                    createdAt = now,
                    updatedAt = now,
                )

            val entity = with(mapper) { original.toJpaEntity(buyerInternalId = 1L, skillInternalId = 1L) }
            val result = with(mapper) { entity.toDomain(buyerPublicId = buyerPublicId, skillPublicId = skillPublicId) }

            assertEquals(status, result.status, "PaymentStatus $status 보존 실패")
        }
    }
}
