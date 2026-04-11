package com.aicrafthub.lab.adapter.outbound.persistence.experiment

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "experiment_variants")
class ExperimentVariantJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "experiment_id", nullable = false)
    val experimentId: Long,
    @Column(name = "skill_id", nullable = false)
    val skillId: Long,
    @Column(name = "variant_label", nullable = false, length = 5)
    val variantLabel: String,
    @Column(name = "traffic_percentage", nullable = false)
    val trafficPercentage: Int = 50,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
