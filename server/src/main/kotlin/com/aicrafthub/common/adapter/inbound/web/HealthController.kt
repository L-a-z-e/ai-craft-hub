package com.aicrafthub.common.adapter.inbound.web

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.time.Instant

/**
 * 애플리케이션 레벨 헬스체크 엔드포인트.
 */
@RestController
@RequestMapping("/api/v1")
class HealthController {
    @GetMapping("/health")
    fun health(): ApiResponse<HealthStatus> =
        ApiResponse.success(
            HealthStatus(
                status = "UP",
                timestamp = Instant.now().toString(),
            ),
        )
}

data class HealthStatus(
    val status: String,
    val timestamp: String,
)
