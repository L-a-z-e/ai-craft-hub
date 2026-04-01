package com.aicrafthub.common.domain.event

import java.time.Instant

/**
 * 도메인 이벤트 마커 인터페이스.
 */
interface DomainEvent {
    val occurredAt: Instant
        get() = Instant.now()
}
