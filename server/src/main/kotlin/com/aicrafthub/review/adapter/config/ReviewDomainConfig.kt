package com.aicrafthub.review.adapter.config

import com.aicrafthub.review.domain.service.review.ReviewDomainService
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ReviewDomainConfig {
    @Bean
    fun reviewDomainService(): ReviewDomainService = ReviewDomainService()
}
