package com.aicrafthub.auth.adapter.inbound.web.user

import com.aicrafthub.auth.adapter.inbound.web.session.MobileApiKeyFilter
import com.aicrafthub.auth.adapter.inbound.web.session.dto.LogoutRequest
import com.aicrafthub.auth.adapter.inbound.web.session.dto.RefreshTokenRequest
import com.aicrafthub.auth.adapter.inbound.web.user.dto.AuthUserResponse
import com.aicrafthub.auth.adapter.inbound.web.user.dto.LoginRequest
import com.aicrafthub.auth.application.dto.shared.LoginCommand
import com.aicrafthub.auth.application.dto.shared.LogoutCommand
import com.aicrafthub.auth.application.dto.shared.RefreshCommand
import com.aicrafthub.auth.application.port.inbound.session.LogoutUseCase
import com.aicrafthub.auth.application.port.inbound.session.RefreshTokenUseCase
import com.aicrafthub.auth.application.port.inbound.user.EmailLoginUseCase
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 모바일 전용 인증 컨트롤러.
 *
 * 웹과 달리 토큰을 httpOnly 쿠키가 아닌 response body로 반환한다.
 * MobileApiKeyFilter에 의해 X-Api-Key 헤더가 사전 검증된 요청만 도달한다.
 *
 * CORS: 웹 도메인을 허용하지 않는다(SecurityConfig의 mobileCorsCofigurationSource 참조).
 * 이를 통해 웹 클라이언트가 모바일 엔드포인트를 위조 호출하는 것을 방지한다.
 */
@Tag(name = "Mobile Auth", description = "모바일 전용 인증 API (X-Api-Key 헤더 필수)")
@RestController
@RequestMapping("/api/v1/auth/mobile")
class MobileAuthController(
    private val emailLoginUseCase: EmailLoginUseCase,
    private val refreshTokenUseCase: RefreshTokenUseCase,
    private val logoutUseCase: LogoutUseCase,
) {
    @Operation(
        summary = "모바일 이메일 로그인",
        description = "이메일/비밀번호로 로그인. 성공 시 액세스 토큰과 리프레시 토큰을 body로 반환한다. X-Api-Key 헤더 필수.",
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "로그인 성공 — body에 토큰 포함"),
            SwaggerApiResponse(responseCode = "401", description = "잘못된 이메일 또는 비밀번호 / API Key 미일치"),
            SwaggerApiResponse(responseCode = "423", description = "계정 잠김"),
        ],
    )
    @Parameter(name = MobileApiKeyFilter.API_KEY_HEADER, description = "모바일 앱 API Key", required = true)
    @PostMapping("/login")
    fun login(
        @Valid @RequestBody body: LoginRequest,
    ): ApiResponse<AuthUserResponse> {
        val result =
            emailLoginUseCase.login(
                LoginCommand(
                    email = body.email,
                    password = body.password,
                ),
            )
        // 모바일은 항상 body에 토큰을 포함한다 (includeTokens = true)
        return ApiResponse.success(AuthUserResponse.from(result, includeTokens = true))
    }

    @Operation(
        summary = "모바일 토큰 갱신",
        description = "refresh token으로 새 액세스/리프레시 토큰을 발급한다. X-Api-Key 헤더 필수.",
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "갱신 성공 — body에 새 토큰 포함"),
            SwaggerApiResponse(responseCode = "401", description = "유효하지 않은 토큰 / API Key 미일치"),
        ],
    )
    @Parameter(name = MobileApiKeyFilter.API_KEY_HEADER, description = "모바일 앱 API Key", required = true)
    @PostMapping("/refresh")
    fun refresh(
        @Valid @RequestBody body: RefreshTokenRequest,
    ): ApiResponse<AuthUserResponse> {
        val result = refreshTokenUseCase.refresh(RefreshCommand(refreshToken = body.refreshToken))
        return ApiResponse.success(AuthUserResponse.from(result, includeTokens = true))
    }

    @Operation(
        summary = "모바일 로그아웃",
        description = "액세스/리프레시 토큰을 블랙리스트에 등록한다. X-Api-Key 헤더 필수.",
    )
    @SwaggerApiResponse(responseCode = "200", description = "로그아웃 성공")
    @Parameter(name = MobileApiKeyFilter.API_KEY_HEADER, description = "모바일 앱 API Key", required = true)
    @PostMapping("/logout")
    fun logout(
        request: HttpServletRequest,
        @RequestBody(required = false) body: LogoutRequest?,
    ): ApiResponse<Nothing> {
        val accessToken = extractBearerToken(request)
        val refreshToken = body?.refreshToken

        if (accessToken != null || refreshToken != null) {
            logoutUseCase.logout(
                LogoutCommand(
                    accessToken = accessToken ?: "",
                    refreshToken = refreshToken ?: "",
                ),
            )
        }
        return ApiResponse.success()
    }

    /**
     * Authorization 헤더에서 Bearer 토큰을 추출한다.
     * 모바일 클라이언트는 쿠키 대신 Authorization 헤더로 토큰을 전달한다.
     */
    private fun extractBearerToken(request: HttpServletRequest): String? {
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
