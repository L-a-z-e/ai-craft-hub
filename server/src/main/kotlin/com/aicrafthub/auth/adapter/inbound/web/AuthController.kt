package com.aicrafthub.auth.adapter.inbound.web

import com.aicrafthub.auth.adapter.config.JwtProperties
import com.aicrafthub.auth.adapter.inbound.web.dto.AuthUserResponse
import com.aicrafthub.auth.adapter.inbound.web.dto.LoginRequest
import com.aicrafthub.auth.adapter.inbound.web.dto.RegisterRequest
import com.aicrafthub.auth.application.dto.AuthResult
import com.aicrafthub.auth.application.dto.LoginCommand
import com.aicrafthub.auth.application.dto.LogoutCommand
import com.aicrafthub.auth.application.dto.RefreshCommand
import com.aicrafthub.auth.application.dto.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.EmailLoginUseCase
import com.aicrafthub.auth.application.port.inbound.LogoutUseCase
import com.aicrafthub.auth.application.port.inbound.RefreshTokenUseCase
import com.aicrafthub.auth.application.port.inbound.RegisterUseCase
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

@Tag(name = "Auth", description = "인증 API")
@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val registerUseCase: RegisterUseCase,
    private val emailLoginUseCase: EmailLoginUseCase,
    private val refreshTokenUseCase: RefreshTokenUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val cookieUtils: CookieUtils,
    private val jwtProperties: JwtProperties,
) {
    @Operation(summary = "이메일 회원가입", description = "이메일/비밀번호/닉네임으로 회원가입. 성공 시 JWT 토큰을 httpOnly cookie로 설정한다.")
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "가입 성공"),
            SwaggerApiResponse(responseCode = "409", description = "이메일 또는 닉네임 중복"),
        ],
    )
    @PostMapping("/register")
    fun register(
        @Valid @RequestBody request: RegisterRequest,
        response: HttpServletResponse,
    ): ApiResponse<AuthUserResponse> {
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = request.email,
                    password = request.password,
                    nickname = request.nickname,
                ),
            )
        setAuthCookies(response, result)
        return ApiResponse.success(AuthUserResponse.from(result))
    }

    @Operation(summary = "이메일 로그인", description = "이메일/비밀번호로 로그인. 성공 시 JWT 토큰을 httpOnly cookie로 설정한다.")
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "로그인 성공"),
            SwaggerApiResponse(responseCode = "401", description = "잘못된 이메일 또는 비밀번호"),
            SwaggerApiResponse(responseCode = "423", description = "계정 잠김"),
        ],
    )
    @PostMapping("/login")
    fun login(
        @Valid @RequestBody request: LoginRequest,
        response: HttpServletResponse,
    ): ApiResponse<AuthUserResponse> {
        val result =
            emailLoginUseCase.login(
                LoginCommand(
                    email = request.email,
                    password = request.password,
                ),
            )
        setAuthCookies(response, result)
        return ApiResponse.success(AuthUserResponse.from(result))
    }

    @Operation(summary = "토큰 갱신", description = "refresh token cookie로 새 access/refresh 토큰을 발급한다.")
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
                ?: throw BusinessException(ErrorCode.INVALID_TOKEN)
        val result = refreshTokenUseCase.refresh(RefreshCommand(refreshToken = refreshToken))
        setAuthCookies(response, result)
        return ApiResponse.success(AuthUserResponse.from(result))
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
