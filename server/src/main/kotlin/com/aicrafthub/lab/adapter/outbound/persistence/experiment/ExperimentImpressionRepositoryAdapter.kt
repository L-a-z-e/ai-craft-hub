package com.aicrafthub.lab.adapter.outbound.persistence.experiment

import com.aicrafthub.lab.application.port.outbound.experiment.ExperimentImpressionRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

/**
 * experiment_impressions 테이블은 experiment_id, variant_id, user_id 모두 Long FK.
 * Port가 UUID를 받으므로 Adapter에서 public_id → internal id 변환한다.
 */
@Repository
class ExperimentImpressionRepositoryAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : ExperimentImpressionRepository {
    override fun save(
        experimentId: UUID,
        variantId: UUID,
        userId: UUID,
    ) {
        val expInternalId = resolveExperimentInternalId(experimentId) ?: return
        val variantInternalId = resolveVariantInternalId(variantId) ?: return
        val userInternalId = resolveUserInternalId(userId) ?: return

        jdbcTemplate.update(
            """
            INSERT INTO experiment_impressions (experiment_id, variant_id, user_id)
            VALUES (?, ?, ?)
            ON CONFLICT (experiment_id, user_id) DO NOTHING
            """.trimIndent(),
            expInternalId,
            variantInternalId,
            userInternalId,
        )
    }

    override fun findVariantIdByExperimentAndUser(
        experimentId: UUID,
        userId: UUID,
    ): UUID? {
        val expInternalId = resolveExperimentInternalId(experimentId) ?: return null
        val userInternalId = resolveUserInternalId(userId) ?: return null

        val variantInternalId =
            jdbcTemplate
                .query(
                    "SELECT variant_id FROM experiment_impressions WHERE experiment_id = ? AND user_id = ?",
                    { rs, _ -> rs.getLong("variant_id") },
                    expInternalId,
                    userInternalId,
                ).firstOrNull() ?: return null

        return resolveVariantPublicId(variantInternalId)
    }

    override fun countByVariantId(variantId: UUID): Long {
        val variantInternalId = resolveVariantInternalId(variantId) ?: return 0L
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM experiment_impressions WHERE variant_id = ?",
            Long::class.java,
            variantInternalId,
        ) ?: 0L
    }

    override fun countByVariantIdInPeriod(
        variantId: UUID,
        startAt: Instant,
        endAt: Instant,
    ): Long {
        val variantInternalId = resolveVariantInternalId(variantId) ?: return 0L
        return jdbcTemplate.queryForObject(
            """
            SELECT COUNT(*) FROM experiment_impressions
            WHERE variant_id = ?
              AND created_at >= ?
              AND created_at < ?
            """.trimIndent(),
            Long::class.java,
            variantInternalId,
            Timestamp.from(startAt),
            Timestamp.from(endAt),
        ) ?: 0L
    }

    /** experiments.public_id(UUID) → experiments.id(Long) */
    private fun resolveExperimentInternalId(publicId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM experiments WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                publicId,
            ).firstOrNull()

    /** experiment_variants.public_id(UUID) → experiment_variants.id(Long) */
    private fun resolveVariantInternalId(publicId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM experiment_variants WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                publicId,
            ).firstOrNull()

    /** experiment_variants.id(Long) → experiment_variants.public_id(UUID) */
    private fun resolveVariantPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM experiment_variants WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()

    /** users.public_id(UUID) → users.id(Long) */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()
}
