package com.aicrafthub.subscription.adapter.config

import com.aicrafthub.subscription.adapter.outbound.external.subscription.MockBillingAdapter
import com.aicrafthub.subscription.adapter.outbound.external.subscription.TossBillingAdapter
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingPort
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.reactive.function.client.WebClient

/**
 * Subscription 모듈 설정.
 * 기존 tossPaymentsWebClient Bean을 재사용하되, payment 모듈 클래스를 직접 참조하지 않는다.
 */
@Configuration
class SubscriptionConfig(
    @Value("\${app.toss-payments.mock:true}")
    private val mock: Boolean,
    @Value("\${app.toss-payments.timeout-seconds:15}")
    private val timeoutSeconds: Long,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Bean
    fun billingPort(tossPaymentsWebClient: WebClient): BillingPort {
        if (mock) {
            log.info("action=billingPortInit, mode=mock — MockBillingAdapter 사용")
            return MockBillingAdapter()
        }
        log.info("action=billingPortInit, mode=live — TossBillingAdapter 사용")
        return TossBillingAdapter(tossPaymentsWebClient, timeoutSeconds)
    }
}
