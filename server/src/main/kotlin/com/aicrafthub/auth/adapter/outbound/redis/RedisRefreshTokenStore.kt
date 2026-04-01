package com.aicrafthub.auth.adapter.outbound.redis

import com.aicrafthub.auth.application.port.outbound.RefreshTokenStore
import com.aicrafthub.auth.application.port.outbound.StoredRefreshToken
import com.aicrafthub.auth.domain.model.UserId
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class RedisRefreshTokenStore(
    private val redisTemplate: StringRedisTemplate,
) : RefreshTokenStore {
    override fun store(
        jti: String,
        userId: UserId,
        familyId: String,
        ttl: Duration,
    ) {
        val key = refreshKey(jti)
        val value = "${userId.value}:$familyId"
        redisTemplate.opsForValue().set(key, value, ttl)
    }

    override fun find(jti: String): StoredRefreshToken? {
        val value = redisTemplate.opsForValue().get(refreshKey(jti)) ?: return null
        val parts = value.split(":", limit = 2)
        return StoredRefreshToken(
            userId = UserId.from(parts[0]),
            familyId = parts[1],
        )
    }

    override fun revoke(jti: String) {
        redisTemplate.delete(refreshKey(jti))
    }

    override fun revokeAllForUser(userId: UserId) {
        val userTokensKey = userTokensKey(userId)
        val jtis = redisTemplate.opsForSet().members(userTokensKey) ?: return
        jtis.forEach { jti -> redisTemplate.delete(refreshKey(jti)) }
        redisTemplate.delete(userTokensKey)
    }

    override fun addToUserTokenSet(
        userId: UserId,
        jti: String,
        ttl: Duration,
    ) {
        val key = userTokensKey(userId)
        redisTemplate.opsForSet().add(key, jti)
        redisTemplate.expire(key, ttl)
    }

    private fun refreshKey(jti: String) = "$KEY_PREFIX:refresh:$jti"

    private fun userTokensKey(userId: UserId) = "$KEY_PREFIX:user-tokens:${userId.value}"

    companion object {
        private const val KEY_PREFIX = "auth"
    }
}
