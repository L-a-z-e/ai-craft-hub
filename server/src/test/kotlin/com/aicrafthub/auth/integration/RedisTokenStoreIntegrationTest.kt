package com.aicrafthub.auth.integration

import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenStore
import com.aicrafthub.auth.application.port.outbound.session.TokenBlacklist
import com.aicrafthub.auth.domain.model.user.UserId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Duration

@DisplayName("Redis 토큰 저장소 통합 테스트")
class RedisTokenStoreIntegrationTest : IntegrationTestBase() {
    @Autowired
    private lateinit var refreshTokenStore: RefreshTokenStore

    @Autowired
    private lateinit var tokenBlacklist: TokenBlacklist

    @Nested
    @DisplayName("RefreshTokenStore")
    inner class RefreshTokenStoreTest {
        @Test
        fun `should_storeAndFind_when_validToken`() {
            val userId = UserId.generate()
            val jti = "test-jti-${System.nanoTime()}"

            refreshTokenStore.store(jti, userId, "family-1", Duration.ofMinutes(5))

            val found = refreshTokenStore.find(jti)
            assertNotNull(found)
            assertEquals(userId, found!!.userId)
            assertEquals("family-1", found.familyId)
        }

        @Test
        fun `should_returnNull_when_revoked`() {
            val userId = UserId.generate()
            val jti = "revoke-jti-${System.nanoTime()}"

            refreshTokenStore.store(jti, userId, "family-1", Duration.ofMinutes(5))
            refreshTokenStore.revoke(jti)

            assertNull(refreshTokenStore.find(jti))
        }

        @Test
        fun `should_revokeAll_when_revokeAllForUser`() {
            val userId = UserId.generate()
            val jti1 = "all-jti-1-${System.nanoTime()}"
            val jti2 = "all-jti-2-${System.nanoTime()}"
            val ttl = Duration.ofMinutes(5)

            refreshTokenStore.store(jti1, userId, "family-1", ttl)
            refreshTokenStore.addToUserTokenSet(userId, jti1, ttl)
            refreshTokenStore.store(jti2, userId, "family-1", ttl)
            refreshTokenStore.addToUserTokenSet(userId, jti2, ttl)

            refreshTokenStore.revokeAllForUser(userId)

            assertNull(refreshTokenStore.find(jti1))
            assertNull(refreshTokenStore.find(jti2))
        }
    }

    @Nested
    @DisplayName("TokenBlacklist")
    inner class TokenBlacklistTest {
        @Test
        fun `should_blacklist_when_added`() {
            val jti = "blacklist-jti-${System.nanoTime()}"

            assertFalse(tokenBlacklist.isBlacklisted(jti))

            tokenBlacklist.blacklist(jti, Duration.ofMinutes(5))

            assertTrue(tokenBlacklist.isBlacklisted(jti))
        }
    }
}
