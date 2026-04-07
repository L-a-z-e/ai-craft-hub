package com.aicrafthub.lab.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "experiment_variants")
class ExperimentVariantJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "experiment_id", nullable = false)
    val experimentId: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(name = "variant_label", nullable = false, length = 1)
    val variantLabel: String,
    @Column(name = "traffic_percentage", nullable = false)
    val trafficPercentage: Int = 50,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
