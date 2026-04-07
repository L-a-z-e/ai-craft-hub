package com.aicrafthub.common.domain.event

import java.time.Instant
import java.util.UUID

/** 팔로우 이벤트. notification 모듈이 수신하여 알림 발송. */
data class UserFollowedEvent(
    val followerId: UUID,
    val followingId: UUID,
    val followerNickname: String,
    override val occurredAt: Instant = Instant.now(),
) : DomainEvent
