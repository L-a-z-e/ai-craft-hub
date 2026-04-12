package com.aicrafthub.auth.adapter.inbound.web.auth

import com.aicrafthub.auth.adapter.config.JwtProperties
import com.aicrafthub.auth.adapter.inbound.web.session.CookieUtils
import com.aicrafthub.auth.adapter.inbound.web.user.dto.AuthUserResponse
import com.aicrafthub.auth.adapter.inbound.web.user.dto.LoginRequest
import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.LoginCommand
import com.aicrafthub.auth.application.port.inbound.user.EmailLoginUseCase
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 이메일 로그인 컨트롤러.
 *
 * 이메일/비밀번호로 인증하고 JWT 토큰을 httpOnly 쿠키로 설정한다.
 */
@Tag(name = "Auth", description = "웹 인증 API (토큰은 httpOnly 쿠키로 반환)")
@RestController
@RequestMapping("/api/v1/auth")
class EmailLoginController(
    private val emailLoginUseCase: EmailLoginUseCase,
    private val cookieUtils: CookieUtils,
    private val jwtProperties: JwtProperties,
) {
    @Operation(
        summary = "이메일 로그인",
        description = "이메일/비밀번호로 로그인. 성공 시 JWT 토큰을 httpOnly cookie로 설정한다. body에 토큰을 포함하지 않는다.",
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "로그인 성공"),
            SwaggerApiResponse(responseCode = "401", description = "잘못된 이메일 또는 비밀번호"),
            SwaggerApiResponse(responseCode = "423", description = "계정 잠김"),
        ],
    )
    @PostMapping("/login")
    fun login(
        @Valid @RequestBody body: LoginRequest,
        response: HttpServletResponse,
    ): ApiResponse<AuthUserResponse> {
        val result =
            emailLoginUseCase.login(
                LoginCommand(
                    email = body.email,
                    password = body.password,
                ),
            )
        setAuthCookies(response, result)
        return ApiResponse.success(AuthUserResponse.from(result, includeTokens = false))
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
