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
 * Jackson 3 KotlinModule을 findAndAddModules()로 자동 등록하여
 * Kotlin data class/value class 역직렬화를 지원한다.
 * enableDefaultTyping으로 @class 타입 정보를 포함하여 제네릭 역직렬화 가능.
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
                .customize { builder ->
                    builder.findAndAddModules()
                }.enableDefaultTyping(typeValidator)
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
                CATEGORIES to defaultConfig.entryTtl(Duration.ofHours(1)),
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
        const val CATEGORIES = "categories"
        const val SKILL_DETAIL = "skillDetail"
        const val SIMILAR_SKILLS = "similarSkills"
    }
}
