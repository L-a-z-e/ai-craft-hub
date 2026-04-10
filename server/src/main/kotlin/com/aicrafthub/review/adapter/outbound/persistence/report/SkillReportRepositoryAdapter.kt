package com.aicrafthub.review.adapter.outbound.persistence.report

import com.aicrafthub.review.application.port.outbound.report.SkillReportRepository
import com.aicrafthub.review.domain.model.report.ReportId
import com.aicrafthub.review.domain.model.report.ReportReason
import com.aicrafthub.review.domain.model.report.ReportStatus
import com.aicrafthub.review.domain.model.report.SkillReport
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

interface SkillReportJpaRepository : JpaRepository<SkillReportJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): SkillReportJpaEntity?
}

@Repository
class SkillReportRepositoryAdapter(
    private val jpaRepository: SkillReportJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
) : SkillReportRepository {
    override fun save(report: SkillReport): SkillReport {
        val reporterInternalId = resolveUserInternalId(report.reporterId) ?: 0L
        val skillInternalId = resolveSkillInternalId(report.skillId) ?: 0L
        val entity =
            SkillReportJpaEntity(
                id = report.internalId,
                publicId = report.id.value,
                reporterId = reporterInternalId,
                skillId = skillInternalId,
                reason = report.reason.name,
                description = report.description,
                status = report.status.name,
                createdAt = report.createdAt,
                updatedAt = report.updatedAt,
            )
        val saved = jpaRepository.save(entity)
        val reporterPublicId = resolveUserPublicId(saved.reporterId) ?: report.reporterId
        val skillPublicId = resolveSkillPublicId(saved.skillId) ?: report.skillId
        return SkillReport(
            id = ReportId(saved.publicId),
            internalId = saved.id,
            reporterId = reporterPublicId,
            skillId = skillPublicId,
            reason =
                runCatching {
                    ReportReason.valueOf(saved.reason)
                }.getOrElse { throw IllegalStateException("잘못된 신고 사유: ${saved.reason}") },
            description = saved.description,
            status =
                runCatching {
                    ReportStatus.valueOf(saved.status)
                }.getOrElse { throw IllegalStateException("잘못된 신고 상태: ${saved.status}") },
            createdAt = saved.createdAt,
            updatedAt = saved.updatedAt,
        )
    }

    /** users.public_id(UUID) → users.id(Long) 조회 */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()

    /** users.id(Long) → users.public_id(UUID) 조회 */
    private fun resolveUserPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM users WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()

    /** skills.public_id(UUID) → skills.id(Long) 조회 */
    private fun resolveSkillInternalId(skillId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                skillId,
            ).firstOrNull()

    /** skills.id(Long) → skills.public_id(UUID) 조회 */
    private fun resolveSkillPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM skills WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()
}
