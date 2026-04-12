package com.aicrafthub.auth.adapter.inbound.web.auth

import com.aicrafthub.auth.adapter.inbound.web.user.dto.ChangePasswordRequest
import com.aicrafthub.auth.application.dto.shared.ChangePasswordCommand
import com.aicrafthub.auth.application.port.inbound.user.ChangePasswordUseCase
import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.domain.model.BusinessException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 계정 관리 컨트롤러.
 *
 * 비밀번호 변경 등 인증된 사용자의 계정 설정을 처리한다.
 */
@Tag(name = "Auth", description = "웹 인증 API (토큰은 httpOnly 쿠키로 반환)")
@RestController
@RequestMapping("/api/v1/auth")
class AccountController(
    private val changePasswordUseCase: ChangePasswordUseCase,
) {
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
}
