package com.aicrafthub.notification.adapter.inbound.web

import com.aicrafthub.notification.adapter.outbound.sse.SseEmitterManager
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
@Tag(name = "SSE", description = "실시간 알림 스트림 API")
@RestController
@RequestMapping("/api/v1/sse")
class SseController(
    private val sseEmitterManager: SseEmitterManager,
) {
    @Operation(summary = "알림 스트림 연결", description = "SSE를 통해 실시간 알림 스트림에 연결한다.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/notifications", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    fun connect(
        @AuthenticationPrincipal userId: String,
    ): SseEmitter = sseEmitterManager.connect(UUID.fromString(userId))
}
