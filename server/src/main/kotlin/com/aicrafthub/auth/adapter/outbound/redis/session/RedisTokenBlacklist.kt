package com.aicrafthub.auth.adapter.outbound.redis.session

import com.aicrafthub.auth.application.port.outbound.session.TokenBlacklist
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class RedisTokenBlacklist(
    private val redisTemplate: StringRedisTemplate,
) : TokenBlacklist {
    override fun blacklist(
        jti: String,
        ttl: Duration,
    ) {
        redisTemplate.opsForValue().set(blacklistKey(jti), "1", ttl)
    }

    override fun isBlacklisted(jti: String): Boolean = redisTemplate.hasKey(blacklistKey(jti))

    private fun blacklistKey(jti: String) = "auth:blacklist:$jti"
}
