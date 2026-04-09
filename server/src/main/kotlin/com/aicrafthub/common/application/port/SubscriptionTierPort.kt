package com.aicrafthub.common.application.port

import java.util.UUID

/**
 * 사용자의 구독 기반 티어를 조회하는 크로스 모듈 포트.
 * subscription 모듈 adapter에서 구현하고, auth 모듈 service에서 사용한다.
 * auth ↔ subscription 간 직접 의존 없이 common 경유로 통신한다.
 */
interface SubscriptionTierPort {
    /**
     * userId(public UUID)에 해당하는 활성 구독 여부를 확인하여
     * 구독 티어 문자열("FREE" 또는 "PRO")을 반환한다.
     */
    fun getTierName(userId: UUID): String
}
