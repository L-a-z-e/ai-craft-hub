package com.aicrafthub.payment.adapter.config.payment

import com.aicrafthub.payment.adapter.outbound.external.payment.MockPGAdapter
import com.aicrafthub.payment.adapter.outbound.external.payment.TossPaymentsAdapter
import com.aicrafthub.payment.adapter.outbound.external.payment.TossPaymentsProperties
import com.aicrafthub.payment.application.port.outbound.payment.PGPort
import org.slf4j.LoggerFactory
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient
import java.util.Base64

/**
 * TossPayments 설정.
 * mock=true(기본값)이면 MockPGAdapter, false이면 TossPaymentsAdapter를 사용한다.
 */
@Configuration
@EnableConfigurationProperties(TossPaymentsProperties::class)
class TossPaymentsConfig(
    private val properties: TossPaymentsProperties,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Bean
    fun tossPaymentsWebClient(): WebClient {
        val encoded = Base64.getEncoder().encodeToString("${properties.secretKey}:".toByteArray())
        return WebClient
            .builder()
            .baseUrl(properties.baseUrl)
            .defaultHeader("Authorization", "Basic $encoded")
            .defaultHeader("Content-Type", "application/json")
            .build()
    }

    @Bean
    fun pgPort(tossPaymentsWebClient: WebClient): PGPort {
        if (properties.mock) {
            log.info("action=pgPortInit, mode=mock — MockPGAdapter 사용")
            return MockPGAdapter()
        }
        log.info("action=pgPortInit, mode=live — TossPaymentsAdapter 사용")
        return TossPaymentsAdapter(tossPaymentsWebClient, properties)
    }
}
