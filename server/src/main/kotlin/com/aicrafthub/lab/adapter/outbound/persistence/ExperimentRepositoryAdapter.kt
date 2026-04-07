package com.aicrafthub.lab.adapter.outbound.persistence

import com.aicrafthub.lab.application.port.outbound.ExperimentRepository
import com.aicrafthub.lab.domain.model.Experiment
import com.aicrafthub.lab.domain.model.ExperimentId
import com.aicrafthub.lab.domain.model.ExperimentStatus
import com.aicrafthub.lab.domain.model.ExperimentVariant
import com.aicrafthub.lab.domain.model.VariantId
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ExperimentRepositoryAdapter(
    private val experimentJpaRepository: ExperimentJpaRepository,
    private val variantJpaRepository: ExperimentVariantJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
) : ExperimentRepository {
    override fun save(experiment: Experiment): Experiment {
        val entity = toEntity(experiment)
        experimentJpaRepository.save(entity)

        // 변형 저장 (최초 생성 시에만)
        experiment.variants.forEach { variant ->
            if (!variantJpaRepository.existsById(variant.id.value)) {
                variantJpaRepository.save(toVariantEntity(experiment.id.value, variant))
            }
        }
        return experiment
    }

    override fun findById(id: ExperimentId): Experiment? {
        val entity = experimentJpaRepository.findById(id.value).orElse(null) ?: return null
        val variants = variantJpaRepository.findByExperimentId(id.value)
        return toDomain(entity, variants)
    }

    override fun findByCreatorId(
        creatorId: UUID,
        page: Int,
        size: Int,
    ): List<Experiment> {
        val sql =
            """
            SELECT * FROM experiments WHERE creator_id = ?
            ORDER BY updated_at DESC LIMIT ? OFFSET ?
            """.trimIndent()

        data class ExperimentRow(
            val id: UUID,
            val rs: Experiment,
        )

        // 1차: 실험 목록 조회 (variant 없이)
        val rows =
            jdbcTemplate.query(sql, { rs, _ ->
                rs.getObject("id", UUID::class.java) to toDomain(rs, emptyList())
            }, creatorId, size, page * size)

        if (rows.isEmpty()) return emptyList()

        // 2차: 모든 variant 일괄 조회 (N+1 방지)
        val experimentIds = rows.map { it.first }
        val allVariants = variantJpaRepository.findByExperimentIdIn(experimentIds).groupBy { it.experimentId }

        return rows.map { (expId, experiment) ->
            val variants = allVariants[expId]?.map { toVariantDomain(it) } ?: emptyList()
            Experiment(
                id = experiment.id,
                creatorId = experiment.creatorId,
                name = experiment.name,
                description = experiment.description,
                status = experiment.status,
                variants = variants,
                winnerVariantId = experiment.winnerVariantId,
                startedAt = experiment.startedAt,
                endedAt = experiment.endedAt,
                createdAt = experiment.createdAt,
                updatedAt = experiment.updatedAt,
            )
        }
    }

    override fun countByCreatorId(creatorId: UUID): Long =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM experiments WHERE creator_id = ?",
            Long::class.java,
            creatorId,
        ) ?: 0L

    private fun toEntity(experiment: Experiment): ExperimentJpaEntity =
        ExperimentJpaEntity(
            id = experiment.id.value,
            creatorId = experiment.creatorId,
            name = experiment.name,
            description = experiment.description,
            status = experiment.status.name,
            winnerVariantId = experiment.winnerVariantId?.value,
            startedAt = experiment.startedAt,
            endedAt = experiment.endedAt,
            createdAt = experiment.createdAt,
            updatedAt = experiment.updatedAt,
        )

    private fun toVariantEntity(
        experimentId: UUID,
        variant: ExperimentVariant,
    ): ExperimentVariantJpaEntity =
        ExperimentVariantJpaEntity(
            id = variant.id.value,
            experimentId = experimentId,
            skillId = variant.skillId,
            variantLabel = variant.variantLabel,
            trafficPercentage = variant.trafficPercentage,
        )

    private fun toDomain(
        entity: ExperimentJpaEntity,
        variants: List<ExperimentVariantJpaEntity>,
    ): Experiment =
        Experiment(
            id = ExperimentId(entity.id),
            creatorId = entity.creatorId,
            name = entity.name,
            description = entity.description,
            status = runCatching { ExperimentStatus.valueOf(entity.status) }.getOrDefault(ExperimentStatus.DRAFT),
            variants = variants.map { toVariantDomain(it) },
            winnerVariantId = entity.winnerVariantId?.let { VariantId(it) },
            startedAt = entity.startedAt,
            endedAt = entity.endedAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )

    private fun toDomain(
        rs: java.sql.ResultSet,
        variants: List<ExperimentVariantJpaEntity>,
    ): Experiment =
        Experiment(
            id = ExperimentId(rs.getObject("id", UUID::class.java)),
            creatorId = rs.getObject("creator_id", UUID::class.java),
            name = rs.getString("name"),
            description = rs.getString("description"),
            status =
                runCatching {
                    ExperimentStatus.valueOf(
                        rs.getString("status"),
                    )
                }.getOrDefault(ExperimentStatus.DRAFT),
            variants = variants.map { toVariantDomain(it) },
            winnerVariantId = rs.getObject("winner_variant_id", UUID::class.java)?.let { VariantId(it) },
            startedAt = rs.getTimestamp("started_at")?.toInstant(),
            endedAt = rs.getTimestamp("ended_at")?.toInstant(),
            createdAt = rs.getTimestamp("created_at").toInstant(),
            updatedAt = rs.getTimestamp("updated_at").toInstant(),
        )

    private fun toVariantDomain(entity: ExperimentVariantJpaEntity): ExperimentVariant =
        ExperimentVariant(
            id = VariantId(entity.id),
            skillId = entity.skillId,
            variantLabel = entity.variantLabel,
            trafficPercentage = entity.trafficPercentage,
        )
}
