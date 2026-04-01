package com.aicrafthub.auth.adapter.inbound.web

import com.aicrafthub.auth.adapter.inbound.web.dto.LoginRequest
import com.aicrafthub.auth.adapter.inbound.web.dto.RefreshRequest
import com.aicrafthub.auth.adapter.inbound.web.dto.RegisterRequest
import com.aicrafthub.auth.adapter.inbound.web.dto.TokenResponse
import com.aicrafthub.auth.application.dto.LoginCommand
import com.aicrafthub.auth.application.dto.LogoutCommand
import com.aicrafthub.auth.application.dto.RefreshCommand
import com.aicrafthub.auth.application.dto.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.EmailLoginUseCase
import com.aicrafthub.auth.application.port.inbound.LogoutUseCase
import com.aicrafthub.auth.application.port.inbound.RefreshTokenUseCase
import com.aicrafthub.auth.application.port.inbound.RegisterUseCase
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import jakarta.validation.Valid
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val registerUseCase: RegisterUseCase,
    private val emailLoginUseCase: EmailLoginUseCase,
    private val refreshTokenUseCase: RefreshTokenUseCase,
    private val logoutUseCase: LogoutUseCase,
) {
    @PostMapping("/register")
    fun register(
        @Valid @RequestBody request: RegisterRequest,
    ): ApiResponse<TokenResponse> {
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = request.email,
                    password = request.password,
                    nickname = request.nickname,
                ),
            )
        return ApiResponse.success(TokenResponse.from(result))
    }

    @PostMapping("/login")
    fun login(
        @Valid @RequestBody request: LoginRequest,
    ): ApiResponse<TokenResponse> {
        val result =
            emailLoginUseCase.login(
                LoginCommand(
                    email = request.email,
                    password = request.password,
                ),
            )
        return ApiResponse.success(TokenResponse.from(result))
    }

    @PostMapping("/refresh")
    fun refresh(
        @Valid @RequestBody request: RefreshRequest,
    ): ApiResponse<TokenResponse> {
        val result =
            refreshTokenUseCase.refresh(
                RefreshCommand(refreshToken = request.refreshToken),
            )
        return ApiResponse.success(TokenResponse.from(result))
    }

    @PostMapping("/logout")
    fun logout(
        @RequestHeader("Authorization") authorization: String,
        @Valid @RequestBody request: RefreshRequest,
    ): ApiResponse<Nothing> {
        if (!authorization.startsWith("Bearer ")) {
            throw com.aicrafthub.common.domain.model.BusinessException(
                com.aicrafthub.common.domain.model.ErrorCode.INVALID_TOKEN,
            )
        }
        val accessToken = authorization.substringAfter("Bearer ")
        logoutUseCase.logout(
            LogoutCommand(
                accessToken = accessToken,
                refreshToken = request.refreshToken,
            ),
        )
        return ApiResponse.success()
    }
}
