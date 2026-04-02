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
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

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

    @PostMapping("/refresh")
    fun refresh(
        request: HttpServletRequest,
        response: HttpServletResponse,
    ): ApiResponse<AuthUserResponse> {
        val refreshToken =
            cookieUtils.extractRefreshToken(request)
                ?: throw com.aicrafthub.common.domain.model.BusinessException(
                    com.aicrafthub.common.domain.model.ErrorCode.INVALID_TOKEN,
                )
        val result = refreshTokenUseCase.refresh(RefreshCommand(refreshToken = refreshToken))
        setAuthCookies(response, result)
        return ApiResponse.success(AuthUserResponse.from(result))
    }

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
