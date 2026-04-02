package com.aicrafthub.auth.adapter.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "app.cookie")
data class CookieProperties(
    val secure: Boolean = false,
    val sameSite: String = "Lax",
    val domain: String? = null,
    val accessTokenName: String = "access_token",
    val refreshTokenName: String = "refresh_token",
    val accessTokenPath: String = "/api",
    val refreshTokenPath: String = "/api/v1/auth/refresh",
)
