package com.aicrafthub.auth.adapter.outbound.security

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "jwt")
data class JwtProperties(
    val accessTokenExpiry: Duration = Duration.ofMinutes(15),
    val refreshTokenExpiry: Duration = Duration.ofDays(7),
    val issuer: String = "ai-craft-hub",
    val privateKeyPath: String? = null,
    val publicKeyPath: String? = null,
)
