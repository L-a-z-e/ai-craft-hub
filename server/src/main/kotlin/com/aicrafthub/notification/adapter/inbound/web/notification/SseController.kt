package com.aicrafthub.notification.adapter.inbound.web.notification

import com.aicrafthub.notification.adapter.outbound.sse.notification.SseEmitterManager
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter
import java.util.UUID

/**
 * SSE 실시간 알림 스트림 컨트롤러.
 */
@Tag(name = "Notifications", description = "알림 관리 API")
@RestController
@RequestMapping("/api/v1/notifications/stream")
class SseController(
    private val sseEmitterManager: SseEmitterManager,
) {
    @Operation(summary = "알림 스트림 연결", description = "SSE를 통해 실시간 알림 스트림에 연결한다.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping(produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun connect(
        @AuthenticationPrincipal userId: UUID,
    ): SseEmitter = sseEmitterManager.connect(userId)
}
