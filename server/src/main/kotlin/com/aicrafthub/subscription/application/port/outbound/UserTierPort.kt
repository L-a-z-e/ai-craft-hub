package com.aicrafthub.subscription.application.port.outbound

import java.util.UUID

/**
 * 사용자 티어 변경 포트 (Anti-Corruption Layer).
 * auth 모듈 도메인에 의존하지 않고, users 테이블을 직접 UPDATE한다.
 */
interface UserTierPort {
    fun updateTier(
        userId: UUID,
        tier: String,
    )
}
