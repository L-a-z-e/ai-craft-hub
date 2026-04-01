package com.aicrafthub.auth.adapter.config

import com.aicrafthub.auth.adapter.outbound.security.JwtProperties
import com.aicrafthub.auth.domain.service.UserDomainService
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Auth 모듈 설정.
 * 도메인 서비스 Bean 등록 + ConfigurationProperties 활성화.
 */
@Configuration
@EnableConfigurationProperties(JwtProperties::class)
class AuthDomainConfig {
    @Bean
    fun userDomainService(): UserDomainService = UserDomainService()
}
