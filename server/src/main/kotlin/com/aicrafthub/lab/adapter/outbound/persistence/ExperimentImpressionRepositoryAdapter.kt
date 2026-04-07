package com.aicrafthub.lab.adapter.outbound.persistence

import com.aicrafthub.lab.application.port.outbound.ExperimentImpressionRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class ExperimentImpressionRepositoryAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : ExperimentImpressionRepository {
    override fun save(
        experimentId: UUID,
        variantId: UUID,
        userId: UUID,
    ) {
        jdbcTemplate.update(
            """
            INSERT INTO experiment_impressions (experiment_id, variant_id, user_id)
            VALUES (?, ?, ?)
            ON CONFLICT (experiment_id, user_id) DO NOTHING
            """.trimIndent(),
            experimentId,
            variantId,
            userId,
        )
    }

    override fun findVariantIdByExperimentAndUser(
        experimentId: UUID,
        userId: UUID,
    ): UUID? =
        jdbcTemplate
            .query(
                "SELECT variant_id FROM experiment_impressions WHERE experiment_id = ? AND user_id = ?",
                { rs, _ -> rs.getObject("variant_id", UUID::class.java) },
                experimentId,
                userId,
            ).firstOrNull()

    override fun countByVariantId(variantId: UUID): Long =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM experiment_impressions WHERE variant_id = ?",
            Long::class.java,
            variantId,
        ) ?: 0L
}
