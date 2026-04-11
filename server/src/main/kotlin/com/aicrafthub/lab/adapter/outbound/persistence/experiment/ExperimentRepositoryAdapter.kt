package com.aicrafthub.lab.adapter.outbound.persistence.experiment

import com.aicrafthub.lab.application.port.outbound.experiment.ExperimentRepository
import com.aicrafthub.lab.domain.model.experiment.Experiment
import com.aicrafthub.lab.domain.model.experiment.ExperimentId
import com.aicrafthub.lab.domain.model.experiment.ExperimentStatus
import com.aicrafthub.lab.domain.model.experiment.ExperimentVariant
import com.aicrafthub.lab.domain.model.experiment.VariantId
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
        val saved = experimentJpaRepository.save(entity)

        // 변형 저장 (최초 생성 시에만 — winnerVariantId 없으면 신규 variants 저장)
        experiment.variants.forEach { variant ->
            if (!variantJpaRepository.existsByPublicId(variant.id.value)) {
                val skillInternalId = resolveSkillInternalId(variant.skillId) ?: return@forEach
                variantJpaRepository.save(toVariantEntity(saved.id, variant, skillInternalId))
            }
        }
        val variants = variantJpaRepository.findByExperimentId(saved.id)
        return toDomain(saved, variants)
    }

    override fun findById(id: ExperimentId): Experiment? {
        val entity = experimentJpaRepository.findByPublicId(id.value) ?: return null
        val variants = variantJpaRepository.findByExperimentId(entity.id)
        return toDomain(entity, variants)
    }

    override fun findByCreatorId(
        creatorId: UUID,
        page: Int,
        size: Int,
    ): List<Experiment> {
        // 1차: creator_id(Long) 조회
        val creatorInternalId = resolveUserInternalId(creatorId) ?: return emptyList()

        val sql =
            """
            SELECT id FROM experiments WHERE creator_id = ?
            ORDER BY updated_at DESC LIMIT ? OFFSET ?
            """.trimIndent()

        val internalIds =
            jdbcTemplate.query(sql, { rs, _ -> rs.getLong("id") }, creatorInternalId, size, page * size)

        if (internalIds.isEmpty()) return emptyList()

        // 2차: JPA로 전체 로드 (N+1 방지 — IN 쿼리)
        val experiments = experimentJpaRepository.findAllById(internalIds).associateBy { it.id }
        val allVariants = variantJpaRepository.findByExperimentIdIn(internalIds).groupBy { it.experimentId }

        return internalIds.mapNotNull { internalId ->
            val exp = experiments[internalId] ?: return@mapNotNull null
            val variants = allVariants[internalId] ?: emptyList()
            toDomain(exp, variants)
        }
    }

    override fun countByCreatorId(creatorId: UUID): Long {
        val creatorInternalId = resolveUserInternalId(creatorId) ?: return 0L
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM experiments WHERE creator_id = ?",
            Long::class.java,
            creatorInternalId,
        ) ?: 0L
    }

    private fun toEntity(experiment: Experiment): ExperimentJpaEntity {
        val creatorInternalId = resolveUserInternalId(experiment.creatorId) ?: 0L
        val winnerVariantInternalId =
            experiment.winnerVariantId?.let {
                resolveVariantInternalId(it.value)
            }
        return ExperimentJpaEntity(
            id = experiment.internalId,
            publicId = experiment.id.value,
            creatorId = creatorInternalId,
            name = experiment.name,
            description = experiment.description,
            status = experiment.status.name,
            winnerVariantId = winnerVariantInternalId,
            resultSummary = experiment.resultSummary,
            startedAt = experiment.startedAt,
            endedAt = experiment.endedAt,
            createdAt = experiment.createdAt,
            updatedAt = experiment.updatedAt,
        )
    }

    private fun toVariantEntity(
        experimentId: Long,
        variant: ExperimentVariant,
        skillInternalId: Long,
    ): ExperimentVariantJpaEntity =
        ExperimentVariantJpaEntity(
            publicId = variant.id.value,
            experimentId = experimentId,
            skillId = skillInternalId,
            variantLabel = variant.variantLabel,
            trafficPercentage = variant.trafficPercentage,
        )

    private fun toDomain(
        entity: ExperimentJpaEntity,
        variants: List<ExperimentVariantJpaEntity>,
    ): Experiment =
        Experiment(
            id = ExperimentId(entity.publicId),
            internalId = entity.id,
            creatorId = resolveUserPublicId(entity.creatorId) ?: entity.publicId,
            name = entity.name,
            description = entity.description,
            status = runCatching { ExperimentStatus.valueOf(entity.status) }.getOrDefault(ExperimentStatus.DRAFT),
            variants = variants.map { toVariantDomain(it) },
            winnerVariantId =
                entity.winnerVariantId?.let {
                    resolveVariantPublicId(it)?.let { uuid ->
                        VariantId(uuid)
                    }
                },
            resultSummary = entity.resultSummary,
            startedAt = entity.startedAt,
            endedAt = entity.endedAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )

    private fun toVariantDomain(entity: ExperimentVariantJpaEntity): ExperimentVariant =
        ExperimentVariant(
            id = VariantId(entity.publicId),
            skillId = resolveSkillPublicId(entity.skillId) ?: UUID.randomUUID(),
            variantLabel = entity.variantLabel,
            trafficPercentage = entity.trafficPercentage,
        )

    /** skills.public_id(UUID) → skills.id(Long) */
    private fun resolveSkillInternalId(skillId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                skillId,
            ).firstOrNull()

    /** skills.id(Long) → skills.public_id(UUID) */
    private fun resolveSkillPublicId(skillInternalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM skills WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                skillInternalId,
            ).firstOrNull()

    /** users.public_id(UUID) → users.id(Long) */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()

    /** users.id(Long) → users.public_id(UUID) */
    private fun resolveUserPublicId(userInternalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM users WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                userInternalId,
            ).firstOrNull()

    /** experiment_variants.public_id(UUID) → experiment_variants.id(Long) */
    private fun resolveVariantInternalId(variantPublicId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM experiment_variants WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                variantPublicId,
            ).firstOrNull()

    /** experiment_variants.id(Long) → experiment_variants.public_id(UUID) */
    private fun resolveVariantPublicId(variantInternalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM experiment_variants WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                variantInternalId,
            ).firstOrNull()
}
