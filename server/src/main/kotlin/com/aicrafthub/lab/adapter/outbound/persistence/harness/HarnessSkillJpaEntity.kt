package com.aicrafthub.lab.adapter.outbound.persistence.harness

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.io.Serializable
import java.time.Instant

/** harness_skills 테이블 복합 PK 클래스 */
data class HarnessSkillId(
    val harnessId: Long = 0L,
    val skillId: Long = 0L,
) : Serializable

@Entity
@Table(name = "harness_skills")
@IdClass(HarnessSkillId::class)
class HarnessSkillJpaEntity(
    @Id
    @Column(name = "harness_id", nullable = false)
    val harnessId: Long,
    @Id
    @Column(name = "skill_id", nullable = false)
    val skillId: Long,
    @Column(name = "order_index", nullable = false)
    val orderIndex: Short,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "configuration", nullable = false, columnDefinition = "jsonb")
    val configuration: String = "{}",
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
