package com.aicrafthub.auth.adapter.outbound.oauth2

import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.security.core.Authentication
import org.springframework.security.web.authentication.AuthenticationSuccessHandler
import org.springframework.stereotype.Component
import java.net.URLEncoder

/**
 * OAuth2 인증 성공 시 프론트엔드로 토큰을 전달한다.
 * 프론트엔드 콜백 URL로 리다이렉트하며, 토큰을 쿼리 파라미터로 전달한다.
 */
@Component
class OAuth2AuthenticationSuccessHandler(
    private val objectMapper: ObjectMapper,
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
            // fragment(#) 사용: 서버 로그/Referer 헤더에 토큰 미노출
            val redirectUrl =
                buildString {
                    append(frontendCallbackUri)
                    append("#accessToken=")
                    append(URLEncoder.encode(result.accessToken, Charsets.UTF_8))
                    append("&refreshToken=")
                    append(URLEncoder.encode(result.refreshToken, Charsets.UTF_8))
                }
            response.sendRedirect(redirectUrl)
        } else {
            response.status = HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            response.contentType = MediaType.APPLICATION_JSON_VALUE
            objectMapper.writeValue(response.writer, mapOf("error" to "Unexpected principal type"))
        }
    }
}
