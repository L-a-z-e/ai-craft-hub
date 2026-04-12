package com.aicrafthub.auth.adapter.inbound.web.auth

import com.aicrafthub.auth.adapter.config.JwtProperties
import com.aicrafthub.auth.adapter.inbound.web.session.CookieUtils
import com.aicrafthub.auth.adapter.inbound.web.user.dto.AuthUserResponse
import com.aicrafthub.auth.adapter.inbound.web.user.dto.RegisterRequest
import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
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
 * 회원가입 컨트롤러.
 *
 * 이메일/비밀번호/닉네임으로 회원가입하고 JWT 토큰을 httpOnly 쿠키로 설정한다.
 */
@Tag(name = "Auth", description = "웹 인증 API (토큰은 httpOnly 쿠키로 반환)")
@RestController
@RequestMapping("/api/v1/auth")
class RegisterController(
    private val registerUseCase: RegisterUseCase,
    private val cookieUtils: CookieUtils,
    private val jwtProperties: JwtProperties,
) {
    @Operation(
        summary = "이메일 회원가입",
        description = "이메일/비밀번호/닉네임으로 회원가입. 성공 시 JWT 토큰을 httpOnly cookie로 설정한다. body에 토큰을 포함하지 않는다.",
    )
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "가입 성공"),
            SwaggerApiResponse(responseCode = "409", description = "이메일 또는 닉네임 중복"),
        ],
    )
    @PostMapping("/register")
    fun register(
        @Valid @RequestBody body: RegisterRequest,
        response: HttpServletResponse,
    ): ApiResponse<AuthUserResponse> {
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = body.email,
                    password = body.password,
                    nickname = body.nickname,
                ),
            )
        setAuthCookies(response, result)
        // 웹은 항상 body에 토큰을 포함하지 않는다 (includeTokens = false)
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
