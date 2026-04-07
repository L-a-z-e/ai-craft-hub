package com.aicrafthub.lab.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "experiment_impressions")
class ExperimentImpressionJpaEntity(
    @Id
    val id: UUID = UUID.randomUUID(),
    @Column(name = "experiment_id", nullable = false)
    val experimentId: UUID,
    @Column(name = "variant_id", nullable = false)
    val variantId: UUID,
    @Column(name = "user_id", nullable = false)
    val userId: UUID,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
