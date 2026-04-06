package com.aicrafthub.common.domain.event

import java.time.Instant
import java.util.UUID

/**
 * 리뷰 작성 이벤트.
 * 새 리뷰가 작성되었을 때 발행된다.
 * 모듈 간 이벤트 공유를 위해 common 패키지에 위치한다.
 */
data class ReviewCreatedEvent(
    val reviewId: UUID,
    val skillId: UUID,
    val skillAuthorId: UUID,
    val reviewerId: UUID,
    val reviewerNickname: String,
    val skillTitle: String,
    val rating: Int,
    override val occurredAt: Instant = Instant.now(),
) : DomainEvent
