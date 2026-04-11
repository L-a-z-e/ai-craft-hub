package com.aicrafthub.payment.adapter.outbound.persistence.payment

import com.aicrafthub.payment.domain.model.payment.PaymentRecord
import com.aicrafthub.payment.domain.model.payment.PaymentRecordId
import com.aicrafthub.payment.domain.model.shared.PgProvider
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("PaymentOrderMapper Round-trip")
class PaymentOrderMapperTest {
    private val mapper = PaymentOrderMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val internalId = 77L
        val orderPublicId = UUID.randomUUID()
        val orderInternalId = 33L
        val confirmedAt = Instant.now().minusSeconds(60)
        val now = Instant.now()

        val original =
            PaymentRecord(
                id = PaymentRecordId(internalId),
                orderId = TransactionId(orderPublicId),
                paymentKey = "toss-payment-key-xyz",
                pgProvider = PgProvider.TOSS,
                method = "카드",
                rawResponse = """{"status":"DONE","amount":9900}""",
                confirmedAt = confirmedAt,
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (orderInternalId 주입)
        val entity = with(mapper) { original.toJpaEntity(orderInternalId = orderInternalId) }

        // entity → domain (orderPublicId 주입)
        val result = with(mapper) { entity.toDomain(orderPublicId = orderPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.orderId, result.orderId)
        assertEquals(original.paymentKey, result.paymentKey)
        assertEquals(original.pgProvider, result.pgProvider)
        assertEquals(original.method, result.method)
        assertEquals(original.rawResponse, result.rawResponse)
        assertEquals(original.confirmedAt, result.confirmedAt)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }

    @Test
    fun `should_preserveFields_when_nullOptionals`() {
        val internalId = 1L
        val orderPublicId = UUID.randomUUID()
        val now = Instant.now()

        val original =
            PaymentRecord(
                id = PaymentRecordId(internalId),
                orderId = TransactionId(orderPublicId),
                paymentKey = "payment-key-minimal",
                pgProvider = PgProvider.TOSS,
                method = null,
                rawResponse = null,
                confirmedAt = null,
                createdAt = now,
                updatedAt = now,
            )

        val entity = with(mapper) { original.toJpaEntity(orderInternalId = 1L) }
        val result = with(mapper) { entity.toDomain(orderPublicId = orderPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.orderId, result.orderId)
        assertEquals(original.method, result.method)
        assertEquals(original.rawResponse, result.rawResponse)
        assertEquals(original.confirmedAt, result.confirmedAt)
    }
}
