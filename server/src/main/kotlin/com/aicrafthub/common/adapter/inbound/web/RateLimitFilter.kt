package com.aicrafthub.common.adapter.inbound.web

import com.aicrafthub.common.adapter.config.RateLimitConfig
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.ErrorResponse
import com.aicrafthub.common.domain.model.CommonErrorCode
import io.github.bucket4j.Bandwidth
import io.github.bucket4j.Bucket
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.http.MediaType
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import tools.jackson.databind.json.JsonMapper
import java.time.Duration
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/**
 * IP/userId 기반 Rate Limiting 필터.
 *
 * Bucket4j token bucket 알고리즘으로 요청을 제한한다.
 * 카테고리별로 다른 제한을 적용한다.
 *
 * | 카테고리       | 경로                                  | 제한          |
 * |--------------|---------------------------------------|--------------|
 * | AUTH         | /auth/login, /auth/register           | 분당 10회     |
 * | PASSWORD_RESET| /auth/password/reset*                | 시간당 3회    |
 * | SSE_STREAM   | /notifications/stream                 | 사용자당 3회  |
 * | UPLOAD       | /skills/{id}/upload-url               | 분당 10회     |
 * | AI_ANALYZE   | /skills/{id}/analyze                  | 시간당 5회    |
 * | SEARCH       | /market/skills GET                    | 분당 60회     |
 * | WRITE        | POST/PUT/PATCH/DELETE                 | 분당 30회     |
 * | API          | 나머지                                 | 분당 100회    |
 *
 * - 비인증 요청: IP 기반 키
 * - 인증 요청: userId 기반 키
 * - 제한 초과 시 429 Too Many Requests + Retry-After 헤더 반환
 */
@Component
@EnableConfigurationProperties(RateLimitConfig::class)
class RateLimitFilter(
    private val rateLimitConfig: RateLimitConfig,
    private val jsonMapper: JsonMapper,
) : OncePerRequestFilter() {
    private val log = LoggerFactory.getLogger(javaClass)
    private val buckets = ConcurrentHashMap<String, Bucket>()
    private val maxBucketSize = 10_000

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        val path = request.requestURI
        return EXCLUDED_PATHS.any { path.startsWith(it) }
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val category = resolveCategory(request)
        val key = resolveKey(request, category)
        val rule = resolveRule(category)
        // 메모리 보호: 최대 크기 초과 시 전체 초기화
        if (buckets.size > maxBucketSize) {
            log.warn("action=rate_limit_bucket_eviction, size={}", buckets.size)
            buckets.clear()
        }
        val bucket = buckets.computeIfAbsent(key) { createBucket(rule) }
        val probe = bucket.tryConsumeAndReturnRemaining(1)

        if (probe.isConsumed) {
            response.setHeader(HEADER_REMAINING, probe.remainingTokens.toString())
            filterChain.doFilter(request, response)
        } else {
            val retryAfterSeconds = Duration.ofNanos(probe.nanosToWaitForRefill).toSeconds() + 1
            log.warn(
                "action=rate_limit_exceeded, key={}, category={}, retryAfter={}s",
                key,
                category,
                retryAfterSeconds,
            )
            writeRateLimitResponse(response, request, retryAfterSeconds)
        }
    }

    private fun resolveCategory(request: HttpServletRequest): Category {
        val path = request.requestURI
        val method = request.method

        return when {
            // 비밀번호 리셋 — 이메일 폭탄 방지를 위해 AUTH보다 먼저 매칭
            path.startsWith("/api/v1/auth/password/reset") ->
                Category.PASSWORD_RESET
            // 인증 엔드포인트 (웹 + 모바일 login/register)
            path.startsWith("/api/v1/auth/login") ||
                path.startsWith("/api/v1/auth/register") ||
                path.startsWith("/api/v1/auth/mobile/login") ->
                Category.AUTH
            // SSE 스트림 — 사용자당 최대 3 동시 연결
            path == "/api/v1/notifications/stream" ->
                Category.SSE_STREAM
            // 파일 업로드 URL 발급
            UPLOAD_URL_PATTERN.matches(path) ->
                Category.UPLOAD
            // AI 분석 — API 비용이 높으므로 시간당 5회로 엄격히 제한
            AI_ANALYZE_PATTERN.matches(path) ->
                Category.AI_ANALYZE
            // 검색
            path.startsWith("/api/v1/market/skills") && method == "GET" ->
                Category.SEARCH
            // 쓰기
            method in listOf("POST", "PUT", "PATCH", "DELETE") ->
                Category.WRITE
            else ->
                Category.API
        }
    }

    private fun resolveKey(
        request: HttpServletRequest,
        category: Category,
    ): String {
        val authentication = SecurityContextHolder.getContext().authentication
        val identifier =
            if (authentication != null && authentication.isAuthenticated && authentication.principal is UUID) {
                "user:${authentication.principal}"
            } else {
                "ip:${extractClientIp(request)}"
            }
        return "$category:$identifier"
    }

    private fun resolveRule(category: Category): RateLimitConfig.LimitRule =
        when (category) {
            Category.AUTH -> rateLimitConfig.auth
            Category.PASSWORD_RESET -> rateLimitConfig.passwordReset
            Category.SSE_STREAM -> rateLimitConfig.sseStream
            Category.UPLOAD -> rateLimitConfig.upload
            Category.AI_ANALYZE -> rateLimitConfig.aiAnalyze
            Category.API -> rateLimitConfig.api
            Category.SEARCH -> rateLimitConfig.search
            Category.WRITE -> rateLimitConfig.write
        }

    private fun createBucket(rule: RateLimitConfig.LimitRule): Bucket {
        val bandwidth =
            Bandwidth
                .builder()
                .capacity(rule.capacity)
                .refillGreedy(rule.refillTokens, Duration.ofSeconds(rule.refillSeconds))
                .build()
        return Bucket.builder().addLimit(bandwidth).build()
    }

    /**
     * 클라이언트 IP 추출.
     * forward-headers-strategy=NATIVE 설정 시 Tomcat이 X-Forwarded-For를 처리하여
     * remoteAddr에 실제 클라이언트 IP가 들어온다. 직접 헤더를 파싱하지 않는다.
     */
    private fun extractClientIp(request: HttpServletRequest): String = request.remoteAddr

    private fun writeRateLimitResponse(
        response: HttpServletResponse,
        request: HttpServletRequest,
        retryAfterSeconds: Long,
    ) {
        val errorCode = CommonErrorCode.RATE_LIMIT_EXCEEDED
        response.status = errorCode.httpStatus
        response.contentType = MediaType.APPLICATION_JSON_VALUE
        response.characterEncoding = "UTF-8"
        response.setHeader(HEADER_RETRY_AFTER, retryAfterSeconds.toString())
        response.setHeader(HEADER_REMAINING, "0")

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

    private enum class Category {
        AUTH,
        PASSWORD_RESET,
        SSE_STREAM,
        UPLOAD,
        AI_ANALYZE,
        API,
        SEARCH,
        WRITE,
    }

    companion object {
        private const val HEADER_RETRY_AFTER = "Retry-After"
        private const val HEADER_REMAINING = "X-RateLimit-Remaining"

        // /api/v1/skills/{skillId}/upload-url 패턴
        private val UPLOAD_URL_PATTERN = Regex("^/api/v1/skills/[^/]+/upload-url$")

        // /api/v1/skills/{skillId}/analyze 패턴
        private val AI_ANALYZE_PATTERN = Regex("^/api/v1/skills/[^/]+/analyze$")

        private val EXCLUDED_PATHS =
            listOf(
                "/actuator/",
                "/swagger-ui/",
                "/swagger-ui.html",
                "/v3/api-docs",
            )
    }
}
