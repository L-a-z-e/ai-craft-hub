package com.aicrafthub.lab.adapter.outbound.persistence

import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfo
import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfoPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.Timestamp
import java.time.Instant
import java.util.UUID

/** ACL: purchases 테이블 직접 쿼리 (모듈 경계 유지) */
@Repository
class LabPurchaseInfoAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : LabPurchaseInfoPort {
    private val selectSql =
        """
        SELECT p.public_id, u.public_id AS buyer_public_id, s.public_id AS skill_public_id,
               p.watermark_hash, p.purchased_at
        FROM purchases p
        JOIN users u ON u.id = p.buyer_id
        JOIN skills s ON s.id = p.skill_id
        """.trimIndent()

    private fun mapRow(rs: java.sql.ResultSet): LabPurchaseInfo =
        LabPurchaseInfo(
            id = rs.getObject("public_id", UUID::class.java),
            buyerId = rs.getObject("buyer_public_id", UUID::class.java),
            skillId = rs.getObject("skill_public_id", UUID::class.java),
            watermarkHash = rs.getString("watermark_hash"),
            purchasedAt = rs.getTimestamp("purchased_at").toInstant(),
        )

    override fun findById(purchaseId: UUID): LabPurchaseInfo? =
        jdbcTemplate
            .query(
                "$selectSql WHERE p.public_id = ?",
                { rs, _ -> mapRow(rs) },
                purchaseId,
            ).firstOrNull()

    override fun findByBuyerAndSkill(
        buyerId: UUID,
        skillId: UUID,
    ): LabPurchaseInfo? =
        jdbcTemplate
            .query(
                "$selectSql WHERE u.public_id = ? AND s.public_id = ?",
                { rs, _ -> mapRow(rs) },
                buyerId,
                skillId,
            ).firstOrNull()

    override fun updateWatermarkHash(
        purchaseId: UUID,
        watermarkHash: String,
    ) {
        jdbcTemplate.update(
            "UPDATE purchases SET watermark_hash = ?, updated_at = NOW() WHERE public_id = ?",
            watermarkHash,
            purchaseId,
        )
    }

    override fun findByWatermarkHash(watermarkHash: String): LabPurchaseInfo? =
        jdbcTemplate
            .query(
                "$selectSql WHERE p.watermark_hash = ?",
                { rs, _ -> mapRow(rs) },
                watermarkHash,
            ).firstOrNull()

    override fun countBySkillId(skillId: UUID): Long =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM purchases p JOIN skills s ON s.id = p.skill_id WHERE s.public_id = ?",
            Long::class.java,
            skillId,
        ) ?: 0L

    override fun countBySkillIdInPeriod(
        skillId: UUID,
        startAt: Instant,
        endAt: Instant,
    ): Long =
        jdbcTemplate.queryForObject(
            """
            SELECT COUNT(*) FROM purchases p
            JOIN skills s ON s.id = p.skill_id
            WHERE s.public_id = ?
              AND p.purchased_at >= ?
              AND p.purchased_at < ?
            """.trimIndent(),
            Long::class.java,
            skillId,
            Timestamp.from(startAt),
            Timestamp.from(endAt),
        ) ?: 0L
}
