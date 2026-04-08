package com.aicrafthub.auth.adapter.config

import com.aicrafthub.auth.adapter.inbound.web.JwtAuthenticationFilter
import com.aicrafthub.auth.adapter.outbound.oauth2.CustomOAuth2UserService
import com.aicrafthub.auth.adapter.outbound.oauth2.OAuth2AuthenticationSuccessHandler
import com.aicrafthub.auth.domain.model.AuthErrorCode
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.ErrorResponse
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.common.domain.model.ErrorCode
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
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
 */
@Configuration
@EnableWebSecurity
class SecurityConfig(
    private val jwtAuthenticationFilter: JwtAuthenticationFilter,
    private val customOAuth2UserService: CustomOAuth2UserService,
    private val oAuth2AuthenticationSuccessHandler: OAuth2AuthenticationSuccessHandler,
    private val jsonMapper: JsonMapper,
    @org.springframework.beans.factory.annotation.Value("\${app.cors.allowed-origins:http://localhost:3000}")
    private val allowedOrigins: String,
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
            .oauth2Login { oauth2 ->
                oauth2
                    .userInfoEndpoint { it.userService(customOAuth2UserService) }
                    .successHandler(oAuth2AuthenticationSuccessHandler)
            }.authorizeHttpRequests { auth ->
                auth
                    // 공개 API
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
        val config = CorsConfiguration()
        config.allowedOrigins = allowedOrigins.split(",")
        config.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        config.allowedHeaders = listOf("*")
        config.allowCredentials = true
        config.maxAge = 3600L

        val source = UrlBasedCorsConfigurationSource()
        source.registerCorsConfiguration("/**", config)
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
