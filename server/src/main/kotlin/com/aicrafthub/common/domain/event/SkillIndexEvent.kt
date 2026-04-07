package com.aicrafthub.common.domain.event

import java.time.Instant
import java.util.UUID

/**
 * 스킬 검색 인덱스 갱신 이벤트.
 * craft 모듈에서 발행 → market 모듈의 OpenSearch 리스너가 수신.
 */
data class SkillIndexEvent(
    val skillId: UUID,
    val action: Action,
    override val occurredAt: Instant = Instant.now(),
) : DomainEvent {
    enum class Action { INDEX, DELETE }
}
