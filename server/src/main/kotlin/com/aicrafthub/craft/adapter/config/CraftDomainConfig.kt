package com.aicrafthub.craft.adapter.config

import com.aicrafthub.craft.adapter.outbound.storage.S3Properties
import com.aicrafthub.craft.domain.service.QualityValidationService
import com.aicrafthub.craft.domain.service.SkillDomainService
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Craft 모듈 설정.
 * 도메인 서비스 Bean 등록 + ConfigurationProperties 활성화.
 */
@Configuration
@EnableConfigurationProperties(S3Properties::class, SkillTemplateProperties::class)
class CraftDomainConfig {
    @Bean
    fun skillDomainService(): SkillDomainService = SkillDomainService()

    @Bean
    fun qualityValidationService(): QualityValidationService = QualityValidationService()
}
