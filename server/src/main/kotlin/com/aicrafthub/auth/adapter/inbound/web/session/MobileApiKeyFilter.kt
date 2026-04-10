package com.aicrafthub.auth.adapter.inbound.web.session

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.ErrorResponse
import com.aicrafthub.common.domain.model.CommonErrorCode
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import tools.jackson.databind.json.JsonMapper

/**
 * 모바일 전용 엔드포인트(`/api/v1/auth/mobile/`)에서 X-Api-Key 헤더를 검증하는 필터.
 *
 * 모바일 앱에 하드코딩된 API Key를 서버 환경변수(MOBILE_API_KEY)와 비교한다.
 * 헤더 미존재 또는 값 불일치 시 401을 반환하고 필터 체인을 중단한다.
 */
@Component
class MobileApiKeyFilter(
    private val jsonMapper: JsonMapper,
    @Value("\${app.mobile.api-key:}")
    private val mobileApiKey: String,
) : OncePerRequestFilter() {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun shouldNotFilter(request: HttpServletRequest): Boolean =
        !request.requestURI.startsWith(MOBILE_AUTH_PATH_PREFIX)

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val providedKey = request.getHeader(API_KEY_HEADER)

        if (mobileApiKey.isBlank()) {
            // 환경변수 미설정 시 보안 차단 — 운영에서 반드시 MOBILE_API_KEY 설정 필요
            log.error("action=mobile_api_key_not_configured, path={}", request.requestURI)
            writeUnauthorizedResponse(response, request)
            return
        }

        if (providedKey.isNullOrBlank() || providedKey != mobileApiKey) {
            log.warn(
                "action=mobile_api_key_rejected, path={}, hasKey={}",
                request.requestURI,
                !providedKey.isNullOrBlank(),
            )
            writeUnauthorizedResponse(response, request)
            return
        }

        filterChain.doFilter(request, response)
    }

    private fun writeUnauthorizedResponse(
        response: HttpServletResponse,
        request: HttpServletRequest,
    ) {
        val errorCode = CommonErrorCode.MOBILE_API_KEY_INVALID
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

    companion object {
        private const val MOBILE_AUTH_PATH_PREFIX = "/api/v1/auth/mobile"
        const val API_KEY_HEADER = "X-Api-Key"
    }
}
