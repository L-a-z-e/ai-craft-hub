package com.aicrafthub.auth.adapter.outbound.redis

import com.aicrafthub.auth.application.port.outbound.RefreshTokenStore
import com.aicrafthub.auth.application.port.outbound.StoredRefreshToken
import com.aicrafthub.auth.domain.model.UserId
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Component
import java.time.Duration

@Component
class RedisRefreshTokenStore(
    private val redisTemplate: StringRedisTemplate,
    private val objectMapper: ObjectMapper,
) : RefreshTokenStore {
    override fun store(
        jti: String,
        userId: UserId,
        familyId: String,
        ttl: Duration,
    ) {
        val key = refreshKey(jti)
        val value =
            objectMapper.writeValueAsString(
                RedisTokenValue(userId = userId.value.toString(), familyId = familyId),
            )
        redisTemplate.opsForValue().set(key, value, ttl)
    }

    override fun find(jti: String): StoredRefreshToken? {
        val raw = redisTemplate.opsForValue().get(refreshKey(jti)) ?: return null
        return try {
            val value = objectMapper.readValue(raw, RedisTokenValue::class.java)
            StoredRefreshToken(
                userId = UserId.from(value.userId),
                familyId = value.familyId,
            )
        } catch (e: Exception) {
            null
        }
    }

    override fun revoke(jti: String) {
        redisTemplate.delete(refreshKey(jti))
    }

    override fun revokeAllForUser(userId: UserId) {
        val userTokensKey = userTokensKey(userId)
        val jtis = redisTemplate.opsForSet().members(userTokensKey) ?: return
        if (jtis.isEmpty()) return

        val keysToDelete = jtis.map { jti -> refreshKey(jti) } + userTokensKey
        redisTemplate.delete(keysToDelete)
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

internal data class RedisTokenValue(
    val userId: String,
    val familyId: String,
)
