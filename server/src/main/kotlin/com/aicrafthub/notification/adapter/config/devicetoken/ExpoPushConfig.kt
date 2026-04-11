package com.aicrafthub.notification.adapter.config.devicetoken

import com.aicrafthub.notification.adapter.outbound.push.devicetoken.ExpoPushProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

/**
 * Expo Push API 연동 설정.
 */
@Configuration
@EnableConfigurationProperties(ExpoPushProperties::class)
class ExpoPushConfig(
    private val properties: ExpoPushProperties,
) {
    @Bean
    fun expoPushWebClient(): WebClient {
        val builder =
            WebClient
                .builder()
                .baseUrl(properties.apiUrl)
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("Accept", "application/json")

        properties.accessToken?.takeIf { it.isNotBlank() }?.let {
            builder.defaultHeader("Authorization", "Bearer $it")
        }

        return builder.build()
    }
}
