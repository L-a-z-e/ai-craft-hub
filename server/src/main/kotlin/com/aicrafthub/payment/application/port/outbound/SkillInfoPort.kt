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

    /**
     * 여러 스킬의 제목을 일괄 조회한다. N+1 방지용 IN 쿼리.
     * PUBLISHED 상태인 스킬만 포함된다. 상태 필터로 제외된 스킬은 Map에 없음.
     */
    fun getSkillTitles(skillIds: Set<UUID>): Map<UUID, String>

    /**
     * 여러 스킬의 가격을 일괄 조회한다. N+1 방지용 IN 쿼리.
     * PUBLISHED 상태인 스킬만 포함된다. 상태 필터로 제외된 스킬은 Map에 없음.
     */
    fun getSkillPrices(skillIds: Set<UUID>): Map<UUID, BigDecimal>

    /**
     * 여러 스킬의 작성자 ID를 일괄 조회한다. N+1 방지용 IN 쿼리.
     * PUBLISHED 상태인 스킬만 포함된다. 상태 필터로 제외된 스킬은 Map에 없음.
     */
    fun getSkillAuthorIds(skillIds: Set<UUID>): Map<UUID, UUID>
}
