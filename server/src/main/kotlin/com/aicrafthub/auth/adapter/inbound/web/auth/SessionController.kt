package com.aicrafthub.auth.adapter.inbound.web.auth

import com.aicrafthub.auth.adapter.config.JwtProperties
import com.aicrafthub.auth.adapter.inbound.web.session.CookieUtils
import com.aicrafthub.auth.adapter.inbound.web.user.dto.AuthUserResponse
import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.LogoutCommand
import com.aicrafthub.auth.application.dto.shared.RefreshCommand
import com.aicrafthub.auth.application.port.inbound.session.LogoutUseCase
import com.aicrafthub.auth.application.port.inbound.session.RefreshTokenUseCase
import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.domain.model.BusinessException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 세션 관리 컨트롤러.
 *
 * 토큰 갱신과 로그아웃을 처리한다.
 */
@Tag(name = "Auth", description = "웹 인증 API (토큰은 httpOnly 쿠키로 반환)")
@RestController
@RequestMapping("/api/v1/auth")
class SessionController(
    private val refreshTokenUseCase: RefreshTokenUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val cookieUtils: CookieUtils,
    private val jwtProperties: JwtProperties,
) {
    @Operation(
        summary = "토큰 갱신",
        description = "refresh token cookie로 새 access/refresh 토큰을 발급한다. 응답은 httpOnly cookie로 설정한다.",
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "갱신 성공"),
            SwaggerApiResponse(responseCode = "401", description = "유효하지 않은 토큰"),
        ],
    )
    @PostMapping("/refresh")
    fun refresh(
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): ApiResponse<AuthUserResponse> {
        val refreshToken =
            cookieUtils.extractRefreshToken(request)
                ?: throw BusinessException(AuthErrorCode.INVALID_TOKEN)
        val result = refreshTokenUseCase.refresh(RefreshCommand(refreshToken = refreshToken))
        setAuthCookies(response, result)
        return ApiResponse.success(AuthUserResponse.from(result, includeTokens = false))
    }

    @Operation(summary = "로그아웃", description = "access/refresh 토큰을 블랙리스트에 등록하고 cookie를 삭제한다.")
    @SwaggerApiResponse(responseCode = "200", description = "로그아웃 성공")
    @PostMapping("/logout")
    fun logout(
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): ApiResponse<Nothing> {
        val accessToken = cookieUtils.extractAccessToken(request)
        val refreshToken = cookieUtils.extractRefreshToken(request)
        if (accessToken != null || refreshToken != null) {
            logoutUseCase.logout(
                LogoutCommand(
                    accessToken = accessToken ?: "",
                    refreshToken = refreshToken ?: "",
                ),
            )
        }
        cookieUtils.clearAuthCookies(response)
        return ApiResponse.success()
    }

    private fun setAuthCookies(
        response: HttpServletResponse,
        result: AuthResult,
    ) {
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
    }
}
