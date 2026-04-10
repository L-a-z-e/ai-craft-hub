package com.aicrafthub.auth.adapter.outbound.external.oauth2

import com.aicrafthub.auth.adapter.config.JwtProperties
import com.aicrafthub.auth.adapter.inbound.web.session.CookieUtils
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper

/**
 * OAuth2 인증 성공 시 httpOnly 쿠키로 토큰을 설정하고 프론트엔드로 리다이렉트한다.
 * 토큰이 URL에 노출되지 않아 보안성이 높다.
 */
@Component
class OAuth2AuthenticationSuccessHandler(
    private val cookieUtils: CookieUtils,
    private val jwtProperties: JwtProperties,
    private val jsonMapper: JsonMapper,
    @Value("\${app.oauth2.redirect-uri:http://localhost:3000/auth/callback}")
    private val frontendCallbackUri: String,
) : AuthenticationSuccessHandler {
    override fun onAuthenticationSuccess(
        request: HttpServletRequest,
        response: HttpServletResponse,
        authentication: Authentication,
    ) {
        val principal = authentication.principal
        if (principal is OAuth2AuthenticatedUser) {
            val result = principal.authResult
            cookieUtils.addAccessTokenCookie(
                response,
                result.accessToken,
                jwtProperties.accessTokenExpiry,
            )
            cookieUtils.addRefreshTokenCookie(
                response,
                result.refreshToken,
                jwtProperties.refreshTokenExpiry,
            )
            response.sendRedirect(frontendCallbackUri)
        } else {
            response.status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            response.contentType = MediaType.APPLICATION_JSON_VALUE
            jsonMapper.writeValue(response.writer, mapOf("error" to "Unexpected principal type"))
        }
    }
}
