package com.aicrafthub.payment.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

/**
 * PG사 결제 기록 JPA 엔티티.
 */
@Entity
@Table(name = "payment_records")
class PaymentRecordJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "transaction_id", nullable = false)
    val transactionId: UUID,
    @Column(name = "payment_key", nullable = false, length = 200)
    val paymentKey: String,
    @Column(name = "pg_provider", nullable = false, length = 30)
    val pgProvider: String,
    @Column(length = 30)
    val method: String? = null,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_response", columnDefinition = "jsonb")
    val rawResponse: String? = null,
    @Column(name = "confirmed_at")
    val confirmedAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
