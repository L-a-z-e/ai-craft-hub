package com.aicrafthub.payment.adapter.config

import com.aicrafthub.payment.domain.service.PaymentDomainService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Payment 도메인 서비스 Bean 등록.
 */
@Configuration
class PaymentDomainConfig {
    @Bean
    fun paymentDomainService(): PaymentDomainService = PaymentDomainService()
}
