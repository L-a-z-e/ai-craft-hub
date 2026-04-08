package com.aicrafthub.auth.adapter.inbound.web

import com.aicrafthub.auth.adapter.config.JwtProperties
import com.aicrafthub.auth.adapter.inbound.web.dto.AuthUserResponse
import com.aicrafthub.auth.adapter.inbound.web.dto.LoginRequest
import com.aicrafthub.auth.adapter.inbound.web.dto.LogoutRequest
import com.aicrafthub.auth.adapter.inbound.web.dto.RefreshTokenRequest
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
import com.aicrafthub.auth.domain.model.AuthErrorCode
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.domain.model.BusinessException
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
        request: HttpServletRequest,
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
        return ApiResponse.success(AuthUserResponse.from(result, isMobileClient(request)))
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
        request: HttpServletRequest,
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
        return ApiResponse.success(AuthUserResponse.from(result, isMobileClient(request)))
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
        @RequestBody(required = false) body: RefreshTokenRequest?,
    ): ApiResponse<AuthUserResponse> {
        val refreshToken =
            cookieUtils.extractRefreshToken(request)
                ?: body?.refreshToken
                ?: throw BusinessException(AuthErrorCode.INVALID_TOKEN)
        val result = refreshTokenUseCase.refresh(RefreshCommand(refreshToken = refreshToken))
        setAuthCookies(response, result)
        return ApiResponse.success(AuthUserResponse.from(result, isMobileClient(request)))
    }

    @Operation(summary = "로그아웃", description = "access/refresh 토큰을 블랙리스트에 등록하고 cookie를 삭제한다.")
    @SwaggerApiResponse(responseCode = "200", description = "로그아웃 성공")
    @PostMapping("/logout")
    fun logout(
        request: HttpServletRequest,
        response: HttpServletResponse,
        @RequestBody(required = false) body: LogoutRequest?,
    ): ApiResponse<Nothing> {
        val accessToken =
            cookieUtils.extractAccessToken(request)
                ?: extractBearerToken(request)
        val refreshToken =
            cookieUtils.extractRefreshToken(request)
                ?: body?.refreshToken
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

    /**
     * Authorization 헤더에서 Bearer 토큰을 추출한다.
     * 모바일 클라이언트는 쿠키 대신 헤더로 토큰을 전달한다.
     */
    private fun extractBearerToken(request: HttpServletRequest): String? {
        val header = request.getHeader("Authorization") ?: return null
        return if (header.startsWith("Bearer ")) {
            header.substring(BEARER_PREFIX_LENGTH)
        } else {
            null
        }
    }

    /**
     * X-Client-Type 헤더로 모바일 클라이언트 여부를 판별한다.
     * 모바일이면 body에 토큰을 포함하고, 웹이면 httpOnly 쿠키만 사용한다.
     */
    private fun isMobileClient(request: HttpServletRequest): Boolean =
        request.getHeader(CLIENT_TYPE_HEADER) == CLIENT_TYPE_MOBILE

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

    companion object {
        private const val BEARER_PREFIX_LENGTH = 7
        private const val CLIENT_TYPE_HEADER = "X-Client-Type"
        private const val CLIENT_TYPE_MOBILE = "mobile"
    }
}
