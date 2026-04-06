package com.aicrafthub.review.application.port.outbound

import java.util.UUID

/**
 * 스킬 소유자/상태 확인 포트.
 * craft 모듈 도메인을 직접 참조하지 않고 skills 테이블을 직접 쿼리.
 */
interface SkillOwnershipPort {
    /** 스킬 작성자 ID 조회. 없으면 null */
    fun getSkillAuthorId(skillId: UUID): UUID?

    /** PUBLISHED 상태인지 확인 */
    fun isPublished(skillId: UUID): Boolean

    /** 스킬 제목 조회. 없으면 null */
    fun getSkillTitle(skillId: UUID): String?
}
