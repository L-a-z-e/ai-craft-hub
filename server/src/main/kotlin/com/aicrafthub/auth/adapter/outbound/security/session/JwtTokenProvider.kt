package com.aicrafthub.auth.adapter.outbound.security.session

import com.aicrafthub.auth.adapter.config.JwtProperties
import com.aicrafthub.auth.application.port.outbound.session.TokenClaims
import com.aicrafthub.auth.application.port.outbound.session.TokenInfo
import com.aicrafthub.auth.application.port.outbound.session.TokenProvider
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import io.jsonwebtoken.Jwts
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.nio.file.Files
import java.nio.file.Path
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.time.Duration
import java.time.Instant
import java.util.Base64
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
        keyPair = loadOrGenerateKeyPair()
    }

    override fun generateAccessToken(user: User): String {
        val now = Instant.now()
        val expiry = now.plus(jwtProperties.accessTokenExpiry)

        return Jwts
            .builder()
            .subject(user.id.value.toString())
            .id(UUID.randomUUID().toString())
            .issuer(jwtProperties.issuer)
            .claim("roles", user.roles.map { it.name })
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

    override fun getRefreshTokenExpiry(): Duration = jwtProperties.refreshTokenExpiry

    override fun validateAccessToken(token: String): TokenClaims? = parseToken(token)

    override fun validateRefreshToken(token: String): TokenClaims? = parseToken(token)

    override fun getAccessTokenRemainingExpiry(token: String): Duration? =
        try {
            val claims =
                Jwts
                    .parser()
                    .verifyWith(keyPair.public as RSAPublicKey)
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
                    .verifyWith(keyPair.public as RSAPublicKey)
                    .build()
                    .parseSignedClaims(token)
                    .payload

            TokenClaims(
                userId = UserId.from(claims.subject),
                jti = claims.id,
                familyId = claims["familyId"] as? String,
                roles = (claims["roles"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            )
        } catch (e: Exception) {
            log.debug("JWT 파싱 실패: {}", e.message)
            null
        }

    private fun loadOrGenerateKeyPair(): KeyPair {
        val privatePath = jwtProperties.privateKeyPath
        val publicPath = jwtProperties.publicKeyPath

        if (privatePath != null && publicPath != null) {
            return loadKeyPairFromFiles(Path.of(privatePath), Path.of(publicPath))
        }

        log.warn("JWT 키 파일 미설정 — RSA 키 쌍을 메모리에서 생성합니다 (dev 전용, 재시작 시 기존 토큰 무효화)")
        val generator = KeyPairGenerator.getInstance("RSA")
        generator.initialize(2048)
        return generator.generateKeyPair()
    }

    private fun loadKeyPairFromFiles(
        privatePath: Path,
        publicPath: Path,
    ): KeyPair {
        val keyFactory = KeyFactory.getInstance("RSA")

        val privateKeyBytes = parsePemFile(Files.readString(privatePath))
        val privateKey = keyFactory.generatePrivate(PKCS8EncodedKeySpec(privateKeyBytes)) as RSAPrivateKey

        val publicKeyBytes = parsePemFile(Files.readString(publicPath))
        val publicKey = keyFactory.generatePublic(X509EncodedKeySpec(publicKeyBytes)) as RSAPublicKey

        log.info("JWT RSA 키 쌍 로드 완료: private={}, public={}", privatePath, publicPath)
        return KeyPair(publicKey, privateKey)
    }

    private fun parsePemFile(pem: String): ByteArray =
        Base64.getDecoder().decode(
            pem
                .replace("-----BEGIN.*-----".toRegex(), "")
                .replace("-----END.*-----".toRegex(), "")
                .replace("\\s".toRegex(), ""),
        )
}
