package com.aicrafthub.lab.adapter.outbound.persistence.experiment

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "experiments")
class ExperimentJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "creator_id", nullable = false)
    val creatorId: Long,
    @Column(nullable = false, length = 200)
    val name: String,
    @Column(columnDefinition = "TEXT")
    val description: String? = null,
    @Column(nullable = false, length = 20)
    val status: String = "DRAFT",
    @Column(name = "winner_variant_id")
    val winnerVariantId: Long? = null,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "result_summary", columnDefinition = "jsonb")
    val resultSummary: String? = null,
    @Column(name = "started_at")
    val startedAt: Instant? = null,
    @Column(name = "ended_at")
    val endedAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
