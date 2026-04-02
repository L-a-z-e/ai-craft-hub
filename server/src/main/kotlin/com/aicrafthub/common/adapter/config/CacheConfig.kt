package com.aicrafthub.common.adapter.config

import org.springframework.cache.annotation.EnableCaching
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.data.redis.cache.RedisCacheConfiguration
import org.springframework.data.redis.cache.RedisCacheManager
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer
import org.springframework.data.redis.serializer.RedisSerializationContext
import org.springframework.data.redis.serializer.StringRedisSerializer
import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator
import java.time.Duration

/**
 * Redis 기반 캐싱 설정.
 *
 * GenericJacksonJsonRedisSerializer.builder()가 classpath의 Jackson 모듈을 자동 등록하므로
 * Kotlin data class/value class 역직렬화가 가능하다. defaultTyping 활성화로 타입 정보도 포함.
 *
 * 캐시별 TTL:
 * - categories: 1시간
 * - skillDetail: 5분
 * - similarSkills: 5분
 */
@Configuration
@EnableCaching
class CacheConfig {
    @Bean
    fun cacheManager(connectionFactory: RedisConnectionFactory): RedisCacheManager {
        val typeValidator =
            BasicPolymorphicTypeValidator
                .builder()
                .allowIfBaseType(Any::class.java)
                .build()
        val jsonSerializer =
            GenericJacksonJsonRedisSerializer
                .builder()
                .enableDefaultTyping(typeValidator)
                .build()

        val defaultConfig =
            RedisCacheConfiguration
                .defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(5))
                .serializeKeysWith(
                    RedisSerializationContext.SerializationPair.fromSerializer(StringRedisSerializer()),
                ).serializeValuesWith(
                    RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer),
                ).prefixCacheNameWith("cache:")

        val cacheConfigs =
            mapOf(
                SKILL_DETAIL to defaultConfig.entryTtl(Duration.ofMinutes(5)),
                SIMILAR_SKILLS to defaultConfig.entryTtl(Duration.ofMinutes(5)),
            )

        return RedisCacheManager
            .builder(connectionFactory)
            .cacheDefaults(defaultConfig)
            .withInitialCacheConfigurations(cacheConfigs)
            .build()
    }

    companion object {
        const val SKILL_DETAIL = "skillDetail"
        const val SIMILAR_SKILLS = "similarSkills"
    }
}
