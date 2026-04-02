package com.aicrafthub.craft.adapter.config

import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * ai-service 연동 설정.
 */
@ConfigurationProperties(prefix = "app.ai-service")
data class AIServiceProperties(
    val baseUrl: String = "http://localhost:8000",
    val timeoutSeconds: Long = 10,
    val internalKey: String = "",
)
