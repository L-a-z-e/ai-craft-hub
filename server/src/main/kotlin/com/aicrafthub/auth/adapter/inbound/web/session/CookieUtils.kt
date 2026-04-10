package com.aicrafthub.auth.adapter.inbound.web.session

import com.aicrafthub.auth.adapter.config.CookieProperties
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.ResponseCookie
import org.springframework.stereotype.Component
import java.time.Duration

/**
 * httpOnly 쿠키 기반 인증 토큰 관리.
 * JavaScript에서 접근 불가하여 XSS 공격으로부터 토큰을 보호한다.
 */
@Component
class CookieUtils(
    private val cookieProperties: CookieProperties,
) {
    fun addAccessTokenCookie(
        response: HttpServletResponse,
        token: String,
        maxAge: Duration,
    ) {
        val cookie =
            buildCookie(
                name = cookieProperties.accessTokenName,
                value = token,
                path = cookieProperties.accessTokenPath,
                maxAge = maxAge,
            )
        response.addHeader("Set-Cookie", cookie.toString())
    }

    fun addRefreshTokenCookie(
        response: HttpServletResponse,
        token: String,
        maxAge: Duration,
    ) {
        val cookie =
            buildCookie(
                name = cookieProperties.refreshTokenName,
                value = token,
                path = cookieProperties.refreshTokenPath,
                maxAge = maxAge,
            )
        response.addHeader("Set-Cookie", cookie.toString())
    }

    fun clearAuthCookies(response: HttpServletResponse) {
        val accessClear =
            buildCookie(
                name = cookieProperties.accessTokenName,
                value = "",
                path = cookieProperties.accessTokenPath,
                maxAge = Duration.ZERO,
            )
        val refreshClear =
            buildCookie(
                name = cookieProperties.refreshTokenName,
                value = "",
                path = cookieProperties.refreshTokenPath,
                maxAge = Duration.ZERO,
            )
        response.addHeader("Set-Cookie", accessClear.toString())
        response.addHeader("Set-Cookie", refreshClear.toString())
    }

    fun extractAccessToken(request: HttpServletRequest): String? =
        extractCookie(request, cookieProperties.accessTokenName)

    fun extractRefreshToken(request: HttpServletRequest): String? =
        extractCookie(request, cookieProperties.refreshTokenName)

    private fun extractCookie(
        request: HttpServletRequest,
        name: String,
    ): String? = request.cookies?.firstOrNull { it.name == name }?.value

    private fun buildCookie(
        name: String,
        value: String,
        path: String,
        maxAge: Duration,
    ): ResponseCookie {
        val builder =
            ResponseCookie
                .from(name, value)
                .httpOnly(true)
                .secure(cookieProperties.secure)
                .path(path)
                .maxAge(maxAge)
                .sameSite(cookieProperties.sameSite)

        cookieProperties.domain?.let { builder.domain(it) }

        return builder.build()
    }
}
