package com.aicrafthub.auth.adapter.config

import com.aicrafthub.auth.adapter.inbound.web.session.JwtAuthenticationFilter
import com.aicrafthub.auth.adapter.inbound.web.session.MobileApiKeyFilter
import com.aicrafthub.auth.adapter.outbound.external.oauth2.CustomOAuth2UserService
import com.aicrafthub.auth.adapter.outbound.external.oauth2.OAuth2AuthenticationSuccessHandler
import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.ErrorResponse
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.common.domain.model.ErrorCode
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.config.http.SessionCreationPolicy
import org.springframework.security.web.AuthenticationEntryPoint
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.access.AccessDeniedHandler
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter
import org.springframework.web.cors.CorsConfiguration
import org.springframework.web.cors.CorsConfigurationSource
import org.springframework.web.cors.UrlBasedCorsConfigurationSource
import tools.jackson.databind.json.JsonMapper

/**
 * API 보안 설정. JWT 인증 필터 + OAuth2 + URL 패턴 기반 인가.
 *
 * 엔드포인트 분리 전략:
 * - `/api/v1/auth/` — 웹 전용. httpOnly 쿠키 기반. CORS allowedOrigins = 웹 도메인
 * - `/api/v1/auth/mobile/` — 모바일 전용. body 토큰 반환. MobileApiKeyFilter로 X-Api-Key 검증.
 *                            CORS에서 웹 도메인을 제외하여 웹 클라이언트가 위조 호출하는 것을 방지.
 */
@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val mobileApiKeyFilter: MobileApiKeyFilter,
    private val customOAuth2UserService: CustomOAuth2UserService,
    private val oAuth2AuthenticationSuccessHandler: OAuth2AuthenticationSuccessHandler,
    private val jsonMapper: JsonMapper,
    @Value("\${app.cors.allowed-origins:http://localhost:3000}")
    private val allowedOrigins: String,
    @Value("\${app.cors.mobile-allowed-origins:}")
    private val mobileAllowedOrigins: String,
) {
    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain =
        http
            .csrf { it.disable() }
            .cors { it.configurationSource(corsConfigurationSource()) }
            .headers { headers ->
                headers.contentTypeOptions { }
                headers.frameOptions { it.deny() }
                headers.referrerPolicy {
                    it.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)
                }
                headers.permissionsPolicy { it.policy("camera=(), microphone=(), geolocation=()") }
            }.sessionManagement {
                it.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            }.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter::class.java)
            .addFilterBefore(mobileApiKeyFilter, JwtAuthenticationFilter::class.java)
            .oauth2Login { oauth2 ->
                oauth2
                    .userInfoEndpoint { it.userService(customOAuth2UserService) }
                    .successHandler(oAuth2AuthenticationSuccessHandler)
            }.authorizeHttpRequests { auth ->
                auth
                    // 모바일 전용 인증 엔드포인트 (MobileApiKeyFilter가 X-Api-Key 사전 검증)
                    .requestMatchers(
                        "/api/v1/auth/mobile/login",
                        "/api/v1/auth/mobile/refresh",
                        "/api/v1/auth/mobile/logout",
                    ).permitAll()
                    // 웹 공개 API
                    .requestMatchers(
                        "/api/v1/health",
                        "/api/v1/auth/login",
                        "/api/v1/auth/register",
                        "/api/v1/auth/refresh",
                        "/api/v1/auth/oauth2/**",
                        "/oauth2/**",
                        "/login/oauth2/**",
                    ).permitAll()
                    // 헬스체크 (인증 불필요)
                    .requestMatchers("/actuator/health")
                    .permitAll()
                    // API 문서
                    .requestMatchers(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                    ).permitAll()
                    // 나머지 actuator는 인증 필요
                    .requestMatchers("/actuator/**")
                    .authenticated()
                    // 공개 프로필 조회
                    .requestMatchers(HttpMethod.GET, "/api/v1/users/{userId}")
                    .permitAll()
                    // Craft 공개 API
                    .requestMatchers(HttpMethod.GET, "/api/v1/skills/{skillId}")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/skills/{skillId}/versions")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/skills/{skillId}/export")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/skills/{skillId}/components")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/categories")
                    .permitAll()
                    // Market 공개 API
                    .requestMatchers(HttpMethod.GET, "/api/v1/market/skills")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/market/skills/autocomplete")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/market/skills/{skillId}")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/market/skills/{skillId}/similar")
                    .permitAll()
                    // Community 공개 API (디스커션 조회)
                    .requestMatchers(HttpMethod.GET, "/api/v1/community/skills/*/discussions")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/community/skills/*/discussions/*")
                    .permitAll()
                    // Review 공개 API
                    .requestMatchers(HttpMethod.GET, "/api/v1/skills/{skillId}/reviews")
                    .permitAll()
                    // Email 인증 콜백 (이메일 링크에서 접근)
                    .requestMatchers(HttpMethod.GET, "/api/v1/email/verify")
                    .permitAll()
                    // Lab 공개 API (Harness 탐색)
                    .requestMatchers(HttpMethod.GET, "/api/v1/lab/harnesses")
                    .permitAll()
                    .requestMatchers(HttpMethod.GET, "/api/v1/lab/harnesses/{harnessId}")
                    .permitAll()
                    // 나머지는 인증 필요
                    .anyRequest()
                    .authenticated()
            }.exceptionHandling { ex ->
                ex.authenticationEntryPoint(authenticationEntryPoint())
                ex.accessDeniedHandler(accessDeniedHandler())
            }.build()

    @Bean
    fun corsConfigurationSource(): CorsConfigurationSource {
        val source = UrlBasedCorsConfigurationSource()

        // 모바일 전용 엔드포인트: 웹 도메인을 CORS 허용 목록에서 제외
        // 모바일 앱은 네이티브 앱이므로 Origin 헤더 자체가 없거나 앱 스킴을 사용한다.
        // 빈 설정이면 브라우저 CORS preflight를 통과시키지 않아 웹 클라이언트 위조 차단.
        val mobileConfig = CorsConfiguration()
        val parsedMobileOrigins = if (mobileAllowedOrigins.isBlank()) emptyList() else mobileAllowedOrigins.split(",")
        mobileConfig.allowedOrigins = parsedMobileOrigins
        mobileConfig.allowedMethods = listOf("POST", "OPTIONS")
        mobileConfig.allowedHeaders = listOf("Content-Type", MobileApiKeyFilter.API_KEY_HEADER, "Authorization")
        mobileConfig.allowCredentials = false
        mobileConfig.maxAge = 3600L
        source.registerCorsConfiguration("/api/v1/auth/mobile/**", mobileConfig)

        // 웹 엔드포인트: 설정된 허용 origin만 허용
        val webConfig = CorsConfiguration()
        webConfig.allowedOrigins = allowedOrigins.split(",")
        webConfig.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        webConfig.allowedHeaders = listOf("*")
        webConfig.allowCredentials = true
        webConfig.maxAge = 3600L
        source.registerCorsConfiguration("/**", webConfig)

        return source
    }

    private fun authenticationEntryPoint() =
        AuthenticationEntryPoint { request, response, _ ->
            writeErrorResponse(response, request, AuthErrorCode.UNAUTHORIZED)
        }

    private fun accessDeniedHandler() =
        AccessDeniedHandler { request, response, _ ->
            writeErrorResponse(response, request, CommonErrorCode.ACCESS_DENIED)
        }

    private fun writeErrorResponse(
        response: HttpServletResponse,
        request: HttpServletRequest,
        errorCode: ErrorCode,
    ) {
        response.status = errorCode.httpStatus
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = "UTF-8"
        val body =
            ApiResponse.error(
                ErrorResponse(
                    code = errorCode.code,
                    message = errorCode.message,
                    path = request.requestURI,
                ),
            )
        jsonMapper.writeValue(response.writer, body)
    }
}
