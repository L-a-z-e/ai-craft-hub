package com.aicrafthub.craft.adapter.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.scheduling.annotation.EnableAsync
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor
import org.springframework.web.reactive.function.client.WebClient
import java.util.concurrent.Executor

/**
 * AI 서비스 연동 설정.
 * WebClient Bean, 비동기 TaskExecutor 등록.
 */
@Configuration
@EnableAsync
@EnableConfigurationProperties(AIServiceProperties::class)
class AIServiceConfig(
    private val properties: AIServiceProperties,
) {
    @Bean
    fun aiServiceWebClient(): WebClient {
        val builder =
            WebClient
                .builder()
                .baseUrl(properties.baseUrl)
                .defaultHeader("Content-Type", "application/json")
        if (properties.internalKey.isNotBlank()) {
            builder.defaultHeader("X-Internal-Key", properties.internalKey)
        }
        return builder.build()
    }

    @Bean("aiTaskExecutor")
    fun aiTaskExecutor(): Executor {
        val executor = ThreadPoolTaskExecutor()
        executor.corePoolSize = 2
        executor.maxPoolSize = 5
        executor.queueCapacity = 50
        executor.setThreadNamePrefix("ai-quality-")
        executor.initialize()
        return executor
    }
}
