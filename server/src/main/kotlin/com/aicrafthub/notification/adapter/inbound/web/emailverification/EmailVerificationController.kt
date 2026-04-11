package com.aicrafthub.notification.adapter.inbound.web.emailverification

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.notification.application.port.inbound.emailverification.VerifyEmailUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 이메일 인증 API.
 */
@Tag(name = "Email Verification", description = "이메일 인증 API")
@Validated
@RestController
@RequestMapping("/api/v1/email")
class EmailVerificationController(
    private val verifyEmailUseCase: VerifyEmailUseCase,
) {
    @Operation(summary = "인증 메일 발송", description = "현재 로그인한 사용자에게 이메일 인증 메일을 발송한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "204", description = "인증 메일 발송 완료")
    @PostMapping("/verify/request")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun requestVerification(
        @AuthenticationPrincipal userId: UUID,
    ) {
        verifyEmailUseCase.requestVerification(userId)
    }

    @Operation(summary = "이메일 인증", description = "이메일 인증 토큰을 검증하여 이메일을 인증한다.")
    @SwaggerApiResponse(responseCode = "200", description = "이메일 인증 성공")
    @GetMapping("/verify")
    fun verify(
        @RequestParam @NotBlank @Size(max = 64) token: String,
    ): ApiResponse<Map<String, String>> {
        verifyEmailUseCase.verify(token)
        return ApiResponse.success(mapOf("message" to "이메일 인증이 완료되었습니다."))
    }
}
