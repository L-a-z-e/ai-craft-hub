package com.aicrafthub.common.domain.event

import java.time.Instant
import java.util.UUID

/** 디스커션(질문/답변) 작성 이벤트. notification 모듈이 수신하여 알림 발송. */
data class DiscussionCreatedEvent(
    val discussionId: UUID,
    val skillId: UUID,
    val skillAuthorId: UUID,
    val authorId: UUID,
    val authorNickname: String,
    val isReply: Boolean,
    override val occurredAt: Instant = Instant.now(),
) : DomainEvent
