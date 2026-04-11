package com.aicrafthub.payment.adapter.outbound.persistence.purchase

import com.aicrafthub.payment.domain.model.purchase.Purchase
import com.aicrafthub.payment.domain.model.purchase.PurchaseId
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("PurchaseMapper Round-trip")
class PurchaseMapperTest {
    private val mapper = PurchaseMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val buyerPublicId = UUID.randomUUID()
        val buyerInternalId = 15L
        val skillPublicId = UUID.randomUUID()
        val skillInternalId = 25L
        val orderPublicId = UUID.randomUUID()
        val orderInternalId = 35L
        val purchasedAt = Instant.now().minusSeconds(3600)
        val now = Instant.now()

        val original =
            Purchase(
                id = PurchaseId(publicId),
                internalId = 88L,
                buyerId = buyerPublicId,
                skillId = skillPublicId,
                orderId = TransactionId(orderPublicId),
                status = "ACTIVE",
                purchasedAt = purchasedAt,
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (external IDs 주입)
        val entity =
            with(mapper) {
                original.toJpaEntity(
                    buyerInternalId = buyerInternalId,
                    skillInternalId = skillInternalId,
                    orderInternalId = orderInternalId,
                )
            }

        // entity → domain (external public IDs 주입)
        val result =
            with(mapper) {
                entity.toDomain(
                    buyerPublicId = buyerPublicId,
                    skillPublicId = skillPublicId,
                    orderPublicId = orderPublicId,
                )
            }

        assertEquals(original.id, result.id)
        assertEquals(original.internalId, result.internalId)
        assertEquals(original.buyerId, result.buyerId)
        assertEquals(original.skillId, result.skillId)
        assertEquals(original.orderId, result.orderId)
        assertEquals(original.status, result.status)
        assertEquals(original.purchasedAt, result.purchasedAt)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }
}
