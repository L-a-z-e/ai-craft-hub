package com.aicrafthub.lab.application.port.outbound

import java.util.UUID

/** 스킬 정보 ACL Port (skills 테이블 직접 조회) */
interface LabSkillInfoPort {
    fun existsPublished(skillId: UUID): Boolean

    fun getAuthorId(skillId: UUID): UUID?

    fun getSkillTitle(skillId: UUID): String?

    fun getSkillSummaries(skillIds: List<UUID>): List<LabSkillSummary>
}

/** 스킬 요약 (조합 분석용) */
data class LabSkillSummary(
    val id: UUID,
    val title: String,
    val description: String,
    val tags: List<String>,
    val content: String?,
)
