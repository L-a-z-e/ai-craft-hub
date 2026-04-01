package com.aicrafthub.auth.adapter.outbound.security

import com.aicrafthub.auth.application.port.outbound.TokenClaims
import com.aicrafthub.auth.application.port.outbound.TokenInfo
import com.aicrafthub.auth.application.port.outbound.TokenProvider
import com.aicrafthub.auth.domain.model.User
import com.aicrafthub.auth.domain.model.UserId
import io.jsonwebtoken.Jwts
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.time.Duration
import java.time.Instant
import java.util.Date
import java.util.UUID

@Component
class JwtTokenProvider(
    private val jwtProperties: JwtProperties,
) : TokenProvider {
    private val log = LoggerFactory.getLogger(javaClass)
    private lateinit var keyPair: KeyPair

    @PostConstruct
    fun init() {
        // dev 환경: 매 시작 시 새 키 쌍 생성. prod에서는 외부 키 로딩으로 교체 필요.
        val generator = KeyPairGenerator.getInstance("RSA")
        generator.initialize(2048)
        keyPair = generator.generateKeyPair()
        log.info("RS256 키 쌍 생성 완료 (dev mode)")
    }

    override fun generateAccessToken(user: User): String {
        val now = Instant.now()
        val expiry = now.plus(jwtProperties.accessTokenExpiry)

        return Jwts
            .builder()
            .subject(user.id.value.toString())
            .id(UUID.randomUUID().toString())
            .issuer(jwtProperties.issuer)
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiry))
            .signWith(keyPair.private)
            .compact()
    }

    override fun generateRefreshToken(user: User): TokenInfo {
        val now = Instant.now()
        val expiry = now.plus(jwtProperties.refreshTokenExpiry)
        val jti = UUID.randomUUID().toString()
        val familyId = UUID.randomUUID().toString()

        val token =
            Jwts
                .builder()
                .subject(user.id.value.toString())
                .id(jti)
                .issuer(jwtProperties.issuer)
                .claim("familyId", familyId)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiry))
                .signWith(keyPair.private)
                .compact()

        return TokenInfo(token = token, jti = jti, familyId = familyId)
    }

    override fun validateAccessToken(token: String): TokenClaims? = parseToken(token)

    override fun validateRefreshToken(token: String): TokenClaims? = parseToken(token)

    override fun getAccessTokenRemainingExpiry(token: String): Duration? =
        try {
            val claims =
                Jwts
                    .parser()
                    .verifyWith(keyPair.public)
                    .build()
                    .parseSignedClaims(token)
                    .payload

            val expiry = claims.expiration.toInstant()
            val remaining = Duration.between(Instant.now(), expiry)
            if (remaining.isNegative) null else remaining
        } catch (e: Exception) {
            null
        }

    private fun parseToken(token: String): TokenClaims? =
        try {
            val claims =
                Jwts
                    .parser()
                    .verifyWith(keyPair.public)
                    .build()
                    .parseSignedClaims(token)
                    .payload

            TokenClaims(
                userId = UserId.from(claims.subject),
                jti = claims.id,
                familyId = claims["familyId"] as? String,
            )
        } catch (e: Exception) {
            log.debug("JWT 파싱 실패: {}", e.message)
            null
        }
}
