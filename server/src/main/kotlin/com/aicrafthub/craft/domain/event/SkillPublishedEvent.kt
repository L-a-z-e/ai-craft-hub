package com.aicrafthub.craft.domain.event

import com.aicrafthub.common.domain.event.DomainEvent
import java.time.Instant
import java.util.UUID

/**
 * 스킬 게시 이벤트.
 * 게시 성공 후 비동기 AI 품질 분석 + 임베딩 생성을 트리거한다.
 */
data class SkillPublishedEvent(
    val skillId: UUID,
    val title: String,
    val description: String,
    val components: List<EventComponentData>,
    val tags: List<String>,
    val skillMd: String?,
    override val occurredAt: Instant = Instant.now(),
) : DomainEvent

/** 이벤트 전용 컴포넌트 데이터 (application 의존 없음) */
data class EventComponentData(
    val type: String,
    val content: String,
)
