package com.aicrafthub.auth.adapter.inbound.web.session

import com.aicrafthub.auth.application.port.outbound.session.TokenBlacklist
import com.aicrafthub.auth.application.port.outbound.session.TokenProvider
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

/**
 * JWT 인증 필터. Cookie 또는 Authorization 헤더에서 토큰을 추출하고 검증한다.
 * 유효하지 않은 토큰은 예외를 던지지 않고, SecurityContext를 설정하지 않는다.
 */
@Component
class JwtAuthenticationFilter(
    private val tokenProvider: TokenProvider,
    private val tokenBlacklist: TokenBlacklist,
    private val cookieUtils: CookieUtils,
) : OncePerRequestFilter() {
    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val token = extractToken(request)
        if (token != null) {
            val claims = tokenProvider.validateAccessToken(token)
            if (claims != null && !tokenBlacklist.isBlacklisted(claims.jti)) {
                val authorities = claims.roles.map { SimpleGrantedAuthority("ROLE_$it") }
                // UserId(value class)는 data class 내에서 boxing 유지됨
                // @AuthenticationPrincipal이 UUID를 기대하므로 .value로 unbox
                val authentication =
                    UsernamePasswordAuthenticationToken(
                        claims.userId.value,
                        null,
                        authorities,
                    )
                SecurityContextHolder.getContext().authentication = authentication
            }
        }
        filterChain.doFilter(request, response)
    }

    private fun extractToken(request: HttpServletRequest): String? {
        // 1. httpOnly Cookie에서 먼저 시도
        cookieUtils.extractAccessToken(request)?.let { return it }

        // 2. Authorization 헤더 fallback (Swagger/API 테스트 호환)
        val header = request.getHeader(AUTHORIZATION_HEADER) ?: return null
        return if (header.startsWith(BEARER_PREFIX)) {
            header.substring(BEARER_PREFIX.length)
        } else {
            null
        }
    }

    companion object {
        private const val AUTHORIZATION_HEADER = "Authorization"
        private const val BEARER_PREFIX = "Bearer "
    }
}
