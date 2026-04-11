package com.aicrafthub.subscription.application.service.subscription

import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import org.slf4j.LoggerFactory
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.data.redis.core.script.RedisScript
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
        val acquired =
            try {
                redisTemplate.opsForValue().setIfAbsent(LOCK_KEY, instanceId, LOCK_TTL)
            } catch (e: Exception) {
                log.warn("action=renewal_lock_check_failed, reason=redis_unavailable, error={}", e.message)
                null
            }
        if (acquired != true) {
            log.info("action=renewal_skipped, reason=lock_not_acquired, instanceId={}", instanceId)
            return
        }

        try {
            doRenew()
        } finally {
            try {
                val deleted = redisTemplate.execute(UNLOCK_SCRIPT, listOf(LOCK_KEY), instanceId)
                if (deleted != 1L) {
                    log.warn(
                        "action=renewal_unlock_noop, instanceId={}, reason=lock_already_expired_or_owned_by_other",
                        instanceId,
                    )
                }
            } catch (e: Exception) {
                log.warn(
                    "action=renewal_unlock_failed, reason=redis_unavailable, instanceId={}, error={}",
                    instanceId,
                    e.message,
                )
            }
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

        /**
         * Redis 락 원자적 해제 Lua script.
         * 현재 인스턴스가 설정한 값과 일치할 때만 삭제하여, TTL 만료 후 타 인스턴스 락을 실수로 해제하는 race condition을 방지한다.
         */
        private val UNLOCK_SCRIPT: RedisScript<Long> =
            RedisScript.of(
                """
                if redis.call('get', KEYS[1]) == ARGV[1] then
                    return redis.call('del', KEYS[1])
                else
                    return 0
                end
                """.trimIndent(),
                Long::class.java,
            )
    }
}
