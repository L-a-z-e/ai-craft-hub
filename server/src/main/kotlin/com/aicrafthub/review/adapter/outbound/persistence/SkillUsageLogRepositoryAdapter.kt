package com.aicrafthub.review.adapter.outbound.persistence

import com.aicrafthub.review.application.port.outbound.SkillUsageLogRepository
import com.aicrafthub.review.domain.model.SkillUsageLog
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "skill_usage_logs")
class SkillUsageLogJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(name = "user_id")
    val userId: UUID? = null,
    @Column(nullable = false, length = 20)
    val action: String,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)

interface SkillUsageLogJpaRepository : JpaRepository<SkillUsageLogJpaEntity, UUID>

@Repository
class SkillUsageLogRepositoryAdapter(
    private val jpaRepository: SkillUsageLogJpaRepository,
) : SkillUsageLogRepository {
    override fun save(log: SkillUsageLog): SkillUsageLog {
        val entity =
            SkillUsageLogJpaEntity(
                id = log.id,
                skillId = log.skillId,
                userId = log.userId,
                action = log.action.name,
                createdAt = log.createdAt,
            )
        jpaRepository.save(entity)
        return log
    }
}
