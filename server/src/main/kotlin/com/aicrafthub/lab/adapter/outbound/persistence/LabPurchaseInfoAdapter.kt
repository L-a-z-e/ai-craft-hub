package com.aicrafthub.lab.adapter.outbound.persistence

import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfo
import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfoPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/** ACL: purchases 테이블 직접 쿼리 (모듈 경계 유지) */
@Repository
class LabPurchaseInfoAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : LabPurchaseInfoPort {
    override fun findById(purchaseId: UUID): LabPurchaseInfo? =
        jdbcTemplate
            .query(
                "SELECT id, buyer_id, skill_id, watermark_hash, purchased_at FROM purchases WHERE id = ?",
                { rs, _ ->
                    LabPurchaseInfo(
                        id = rs.getObject("id", UUID::class.java),
                        buyerId = rs.getObject("buyer_id", UUID::class.java),
                        skillId = rs.getObject("skill_id", UUID::class.java),
                        watermarkHash = rs.getString("watermark_hash"),
                        purchasedAt = rs.getTimestamp("purchased_at").toInstant(),
                    )
                },
                purchaseId,
            ).firstOrNull()

    override fun findByBuyerAndSkill(
        buyerId: UUID,
        skillId: UUID,
    ): LabPurchaseInfo? =
        jdbcTemplate
            .query(
                "SELECT id, buyer_id, skill_id, watermark_hash, purchased_at FROM purchases WHERE buyer_id = ? AND skill_id = ?",
                { rs, _ ->
                    LabPurchaseInfo(
                        id = rs.getObject("id", UUID::class.java),
                        buyerId = rs.getObject("buyer_id", UUID::class.java),
                        skillId = rs.getObject("skill_id", UUID::class.java),
                        watermarkHash = rs.getString("watermark_hash"),
                        purchasedAt = rs.getTimestamp("purchased_at").toInstant(),
                    )
                },
                buyerId,
                skillId,
            ).firstOrNull()

    override fun updateWatermarkHash(
        purchaseId: UUID,
        watermarkHash: String,
    ) {
        jdbcTemplate.update(
            "UPDATE purchases SET watermark_hash = ?, updated_at = NOW() WHERE id = ?",
            watermarkHash,
            purchaseId,
        )
    }

    override fun findByWatermarkHash(watermarkHash: String): LabPurchaseInfo? =
        jdbcTemplate
            .query(
                "SELECT id, buyer_id, skill_id, watermark_hash, purchased_at FROM purchases WHERE watermark_hash = ?",
                { rs, _ ->
                    LabPurchaseInfo(
                        id = rs.getObject("id", UUID::class.java),
                        buyerId = rs.getObject("buyer_id", UUID::class.java),
                        skillId = rs.getObject("skill_id", UUID::class.java),
                        watermarkHash = rs.getString("watermark_hash"),
                        purchasedAt = rs.getTimestamp("purchased_at").toInstant(),
                    )
                },
                watermarkHash,
            ).firstOrNull()

    override fun countBySkillId(skillId: UUID): Long =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM purchases WHERE skill_id = ?",
            Long::class.java,
            skillId,
        ) ?: 0L
}
