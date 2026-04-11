package com.aicrafthub.review.adapter.outbound.persistence.usage

import com.aicrafthub.review.application.port.outbound.usage.SkillUsageLogRepository
import com.aicrafthub.review.domain.model.usage.SkillUsageLog
import com.aicrafthub.review.domain.model.usage.UsageAction
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "skill_usage_logs")
class SkillUsageLogJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "skill_id", nullable = false)
    val skillId: Long,
    @Column(name = "user_id")
    val userId: Long? = null,
    @Column(nullable = false, length = 20)
    val action: String,
    @Column(name = "ip_address", length = 45)
    val ipAddress: String? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)

interface SkillUsageLogJpaRepository : JpaRepository<SkillUsageLogJpaEntity, Long>

@Repository
class SkillUsageLogRepositoryAdapter(
    private val jpaRepository: SkillUsageLogJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
) : SkillUsageLogRepository {
    override fun save(log: SkillUsageLog): SkillUsageLog {
        val skillInternalId = resolveSkillInternalId(log.skillId) ?: 0L
        val userInternalId = log.userId?.let { resolveUserInternalId(it) }
        val entity =
            SkillUsageLogJpaEntity(
                id = log.id,
                skillId = skillInternalId,
                userId = userInternalId,
                action = log.action.name,
                ipAddress = log.ipAddress,
                createdAt = log.createdAt,
            )
        val saved = jpaRepository.save(entity)
        return log.copy(id = saved.id)
    }

    /** skills.public_id(UUID) → skills.id(Long) 조회 */
    private fun resolveSkillInternalId(skillId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                skillId,
            ).firstOrNull()

    /** users.public_id(UUID) → users.id(Long) 조회 */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()
}

private fun SkillUsageLogJpaEntity.toDomain(
    skillPublicId: UUID,
    userPublicId: UUID?,
): SkillUsageLog =
    SkillUsageLog(
        id = id,
        skillId = skillPublicId,
        userId = userPublicId,
        action =
            runCatching { UsageAction.valueOf(action) }
                .getOrElse { throw IllegalStateException("잘못된 사용 액션: $action") },
        ipAddress = ipAddress,
        createdAt = createdAt,
    )
