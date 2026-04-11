package com.aicrafthub.notification.adapter.outbound.push.devicetoken

import com.aicrafthub.notification.application.port.outbound.devicetoken.DeviceTokenRepository
import com.aicrafthub.notification.application.port.outbound.devicetoken.PushNotificationPort
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import java.time.Duration
import java.util.UUID

/**
 * Expo Push API 기반 모바일 푸시 알림 어댑터.
 * best-effort: 실패 시 로그만 남기고 예외를 전파하지 않는다.
 */
@Component
class ExpoPushAdapter(
    private val expoPushWebClient: WebClient,
    private val deviceTokenRepository: DeviceTokenRepository,
) : PushNotificationPort {
    private val log = LoggerFactory.getLogger(javaClass)

    companion object {
        private val PUSH_TIMEOUT = Duration.ofSeconds(10)
    }

    @CircuitBreaker(name = "expoPush", fallbackMethod = "pushFallback")
    override fun sendToUser(
        userId: UUID,
        title: String,
        message: String,
        data: Map<String, String>,
    ) {
        val tokens = deviceTokenRepository.findByUserId(userId)
        if (tokens.isEmpty()) {
            log.debug("action=push_skip, userId={}, reason=no_device_tokens", userId)
            return
        }

        val pushTokens = tokens.map { it.token }
        val requestBody =
            mapOf(
                "to" to pushTokens,
                "title" to title,
                "body" to message,
                "data" to data,
            )

        expoPushWebClient
            .post()
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(String::class.java)
            .timeout(PUSH_TIMEOUT)
            .subscribe(
                { log.info("action=push_sent, userId={}, tokenCount={}", userId, pushTokens.size) },
                { e -> log.warn("action=push_send_failed, userId={}, error={}", userId, e.message, e) },
            )
    }

    @Suppress("unused")
    private fun pushFallback(
        userId: UUID,
        title: String,
        message: String,
        data: Map<String, String>,
        t: Throwable,
    ) {
        log.warn("action=push_circuit_open, userId={}, error={}", userId, t.message)
    }
}
