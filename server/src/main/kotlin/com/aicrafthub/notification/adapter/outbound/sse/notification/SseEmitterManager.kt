package com.aicrafthub.notification.adapter.outbound.sse.notification

import com.aicrafthub.notification.application.dto.shared.NotificationResult
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.TimeUnit

/**
 * SSE 연결 관리자.
 * userId별 SseEmitter 목록을 관리하고, 알림을 실시간 전송한다.
 */
@Component
class SseEmitterManager {
    private val log = LoggerFactory.getLogger(javaClass)
    private val emitters = ConcurrentHashMap<UUID, MutableList<SseEmitter>>()

    companion object {
        private val SSE_TIMEOUT = TimeUnit.MINUTES.toMillis(30)
        private const val MAX_EMITTERS_PER_USER = 5
    }

    /**
     * 새 SSE 연결을 생성한다. 사용자당 최대 5개 ��결로 제한.
     */
    fun connect(userId: UUID): SseEmitter {
        val emitter = SseEmitter(SSE_TIMEOUT)
        val userEmitters = emitters.computeIfAbsent(userId) { CopyOnWriteArrayList() }

        // 사용자당 연결 수 제한 — 초과 시 가장 오래된 연결 종료
        while (userEmitters.size >= MAX_EMITTERS_PER_USER) {
            val oldest = userEmitters.removeFirstOrNull() ?: break
            oldest.complete()
        }

        userEmitters.add(emitter)

        emitter.onCompletion { removeEmitter(userId, emitter) }
        emitter.onTimeout { removeEmitter(userId, emitter) }
        emitter.onError { removeEmitter(userId, emitter) }

        // 초기 연결 확인 이벤트
        try {
            emitter.send(SseEmitter.event().name("connected").data("ok"))
        } catch (e: Exception) {
            removeEmitter(userId, emitter)
        }

        log.debug("action=sse_connected, userId={}", userId)
        return emitter
    }

    /**
     * userId에 연결된 모든 SSE 클라이언트에 알림을 전송한다.
     */
    fun sendToUser(
        userId: UUID,
        notification: NotificationResult,
    ) {
        val userEmitters = emitters[userId] ?: return
        val deadEmitters = mutableListOf<SseEmitter>()

        userEmitters.forEach { emitter ->
            try {
                emitter.send(SseEmitter.event().name("notification").data(notification))
            } catch (e: Exception) {
                deadEmitters.add(emitter)
            }
        }

        deadEmitters.forEach { removeEmitter(userId, it) }
    }

    private fun removeEmitter(
        userId: UUID,
        emitter: SseEmitter,
    ) {
        emitters[userId]?.remove(emitter)
        if (emitters[userId]?.isEmpty() == true) {
            emitters.remove(userId)
        }
        log.debug("action=sse_disconnected, userId={}", userId)
    }
}
