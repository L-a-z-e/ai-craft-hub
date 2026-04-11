package com.aicrafthub.subscription.application.service.subscription

import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import org.slf4j.LoggerFactory
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant

/**
 * 구독 자동 갱신 스케줄러.
 * 매시간 정각에 갱신 대상 구독을 찾아 결제를 시도한다.
 *
 * - @Transactional 없음: 전체 루프를 하나의 트랜잭션으로 묶으면 한 건 실패 시 전체 롤백.
 * - 각 건의 트랜잭션은 SubscriptionRenewalProcessor(REQUIRES_NEW)가 담당한다.
 * - Redis SETNX 분산 락으로 다중 인스턴스 중복 실행을 방지한다.
 */
@Component
class SubscriptionRenewalScheduler(
    private val subscriptionRepository: SubscriptionRepository,
    private val processor: SubscriptionRenewalProcessor,
    private val redisTemplate: StringRedisTemplate,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "0 0 * * * *")
    fun renewDueSubscriptions() {
        val instanceId = System.getenv("HOSTNAME") ?: "unknown"
        val acquired = redisTemplate.opsForValue().setIfAbsent(LOCK_KEY, instanceId, LOCK_TTL)
        if (acquired != true) {
            log.info("action=renewal_skipped, reason=lock_not_acquired, instanceId={}", instanceId)
            return
        }

        try {
            doRenew()
        } finally {
            redisTemplate.delete(LOCK_KEY)
        }
    }

    private fun doRenew() {
        val now = Instant.now()
        val dueSubscriptions = subscriptionRepository.findDueForRenewal(now)

        if (dueSubscriptions.isEmpty()) {
            return
        }
        log.info("action=renewalCheck, dueCount={}", dueSubscriptions.size)

        // 갱신 대상 구독 처리 — 개별 실패가 다른 구독에 영향을 주지 않도록 try-catch 격리
        for (subscription in dueSubscriptions) {
            try {
                processor.renewSingle(subscription)
            } catch (e: Exception) {
                log.error(
                    "action=renewError, subscriptionId={}, error={}",
                    subscription.id.value,
                    e.message,
                )
            }
        }

        // 취소된 구독 중 기간 만료된 것 처리
        val expiredCancelled = subscriptionRepository.findExpiredCancelled(now)
        for (subscription in expiredCancelled) {
            try {
                processor.expireCancelled(subscription)
            } catch (e: Exception) {
                log.error(
                    "action=cancelledExpireError, subscriptionId={}, error={}",
                    subscription.id.value,
                    e.message,
                )
            }
        }
    }

    companion object {
        private const val LOCK_KEY = "subscription:renewal:lock"
        private val LOCK_TTL = Duration.ofMinutes(5)
    }
}
