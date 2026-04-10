package com.aicrafthub.auth.adapter.inbound.web.user

import com.aicrafthub.auth.adapter.config.JwtProperties
import com.aicrafthub.auth.adapter.inbound.web.session.CookieUtils
import com.aicrafthub.auth.adapter.inbound.web.user.dto.AuthUserResponse
import com.aicrafthub.auth.adapter.inbound.web.user.dto.ChangePasswordRequest
import com.aicrafthub.auth.adapter.inbound.web.user.dto.LoginRequest
import com.aicrafthub.auth.adapter.inbound.web.user.dto.RegisterRequest
import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.ChangePasswordCommand
import com.aicrafthub.auth.application.dto.shared.LoginCommand
import com.aicrafthub.auth.application.dto.shared.LogoutCommand
import com.aicrafthub.auth.application.dto.shared.RefreshCommand
import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.session.LogoutUseCase
import com.aicrafthub.auth.application.port.inbound.session.RefreshTokenUseCase
import com.aicrafthub.auth.application.port.inbound.user.ChangePasswordUseCase
import com.aicrafthub.auth.application.port.inbound.user.EmailLoginUseCase
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.domain.model.BusinessException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 웹 전용 인증 컨트롤러.
 *
 * 토큰을 httpOnly 쿠키로 반환한다. body에는 토큰을 포함하지 않아 XSS로부터 보호한다.
 * 모바일 클라이언트는 `/api/v1/auth/mobile/` 엔드포인트를 사용해야 한다.
 */
@Tag(name = "Auth", description = "웹 인증 API (토큰은 httpOnly 쿠키로 반환)")
@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val registerUseCase: RegisterUseCase,
    private val emailLoginUseCase: EmailLoginUseCase,
    private val refreshTokenUseCase: RefreshTokenUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val changePasswordUseCase: ChangePasswordUseCase,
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

    @Operation(summary = "비밀번호 변경", description = "현재 비밀번호를 검증한 후 새 비밀번호로 교체한다. 소셜 로그인 전용 계정은 변경 불가.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "200", description = "변경 성공"),
            SwaggerApiResponse(responseCode = "401", description = "현재 비밀번호 불일치 또는 인증 필요"),
        ],
    )
    @PostMapping("/password/change")
    fun changePassword(
        @AuthenticationPrincipal userId: UUID?,
        @Valid @RequestBody body: ChangePasswordRequest,
    ): ApiResponse<Nothing> {
        val id = userId?.let { UserId(it) } ?: throw BusinessException(AuthErrorCode.UNAUTHORIZED)
        changePasswordUseCase.changePassword(
            ChangePasswordCommand(
                userId = id,
                currentPassword = body.currentPassword,
                newPassword = body.newPassword,
            ),
        )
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
