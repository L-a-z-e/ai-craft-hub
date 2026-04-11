package com.aicrafthub.notification.adapter.outbound.sse.notification

import com.aicrafthub.notification.application.dto.shared.NotificationResult
import com.aicrafthub.notification.application.port.outbound.notification.SseEmitterPort
import com.fasterxml.jackson.databind.json.JsonMapper
import org.slf4j.LoggerFactory
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.data.redis.listener.ChannelTopic
import org.springframework.data.redis.listener.RedisMessageListenerContainer
import org.springframework.data.redis.listener.adapter.MessageListenerAdapter
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * Redis Pub/Sub를 통한 SSE 브로드캐스터.
 * 다중 인스턴스 환경에서 알림을 모든 서버 인스턴스에 전파한다.
 */
@Component
class RedisSseBroadcaster(
    private val redisTemplate: StringRedisTemplate,
    private val sseEmitterManager: SseEmitterManager,
    private val objectMapper: JsonMapper,
    listenerContainer: RedisMessageListenerContainer,
) : SseEmitterPort {
    private val log = LoggerFactory.getLogger(javaClass)

    companion object {
        const val CHANNEL = "notification:sse"
    }

    init {
        val listenerAdapter = MessageListenerAdapter(this, "onMessage")
        listenerAdapter.afterPropertiesSet()
        listenerContainer.addMessageListener(listenerAdapter, ChannelTopic(CHANNEL))
    }

    /**
     * Redis Pub/Sub 채널로 알림을 발행한다.
     */
    override fun send(
        userId: UUID,
        notification: NotificationResult,
    ) {
        try {
            val message = objectMapper.writeValueAsString(SseMessage(userId, notification))
            redisTemplate.convertAndSend(CHANNEL, message)
        } catch (e: Exception) {
            log.error("action=redis_publish_failed, userId={}", userId, e)
            // fallback: 로컬 SSE에 직접 전송
            sseEmitterManager.sendToUser(userId, notification)
        }
    }

    /**
     * Redis 메시지 수신 핸들러.
     */
    fun onMessage(message: String) {
        try {
            val sseMessage = objectMapper.readValue(message, SseMessage::class.java)
            sseEmitterManager.sendToUser(sseMessage.userId, sseMessage.notification)
        } catch (e: Exception) {
            log.error("action=redis_message_parse_failed", e)
        }
    }
}

/**
 * Redis Pub/Sub 전송 메시지.
 */
data class SseMessage(
    val userId: UUID,
    val notification: NotificationResult,
)
