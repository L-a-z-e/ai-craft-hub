package com.aicrafthub.payment.application.port.outbound

import java.math.BigDecimal
import java.util.UUID

/**
 * 스킬 정보 조회 포트.
 * craft 모듈에 직접 의존하지 않고, 간접 참조로 필요한 정보만 가져온다.
 */
interface SkillInfoPort {
    /**
     * 스킬의 가격을 조회한다.
     * 스킬이 존재하지 않거나 무료이면 null을 반환한다.
     */
    fun getSkillPrice(skillId: UUID): BigDecimal?

    /**
     * 스킬 작성자의 ID를 조회한다.
     * 스킬이 존재하지 않으면 null을 반환한다.
     */
    fun getSkillAuthorId(skillId: UUID): UUID?

    /**
     * 스킬 제목을 조회한다.
     * 스킬이 존재하지 않으면 null을 반환한다.
     */
    fun getSkillTitle(skillId: UUID): String?
}
