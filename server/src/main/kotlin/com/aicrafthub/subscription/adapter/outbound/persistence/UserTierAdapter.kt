package com.aicrafthub.subscription.adapter.outbound.persistence

import com.aicrafthub.subscription.application.port.outbound.UserTierPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 사용자 티어 변경 Adapter.
 * V43 migration 이후 users 테이블에 tier 컬럼이 제거되었다.
 * 티어는 subscriptions 테이블의 ACTIVE 상태로 판단하므로 이 어댑터는 no-op 처리한다.
 */
@Component
class UserTierAdapter : UserTierPort {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun updateTier(
        userId: UUID,
        tier: String,
    ) {
        // no-op: 티어는 subscriptions.status로 실시간 판단. 별도 컬럼 업데이트 불필요.
        log.debug("action=updateTier(no-op), userId={}, tier={}", userId, tier)
    }
}
