package com.aicrafthub.auth.adapter.inbound.web.user

import com.aicrafthub.auth.adapter.inbound.web.user.dto.PublicUserProfileResponse
import com.aicrafthub.auth.adapter.inbound.web.user.dto.UpdateProfileRequest
import com.aicrafthub.auth.adapter.inbound.web.user.dto.UserProfileResponse
import com.aicrafthub.auth.application.dto.user.UpdateProfileCommand
import com.aicrafthub.auth.application.port.inbound.user.ProfileUseCase
import com.aicrafthub.auth.application.port.inbound.user.WithdrawUserUseCase
import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.domain.model.BusinessException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 사용자 프로필 API.
 *
 * @AuthenticationPrincipal은 UUID?로 받아 null 시 401 반환.
 * value class(UserId)를 직접 받으면 비인증 시 NPE가 발생하므로 UUID로 받고 변환한다.
 */
@Tag(name = "User", description = "사용자 프로필 API")
@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val profileUseCase: ProfileUseCase,
    private val withdrawUserUseCase: WithdrawUserUseCase,
) {
    @Operation(summary = "내 프로필 조회", description = "인증된 사용자의 상세 프로필을 조회한다.")
    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/me")
    fun getMyProfile(
        @AuthenticationPrincipal userId: UUID?,
    ): ApiResponse<UserProfileResponse> {
        val id = requireUserId(userId)
        val profile = profileUseCase.getProfile(id)
        return ApiResponse.success(UserProfileResponse.from(profile))
    }

    @Operation(summary = "내 프로필 수정", description = "닉네임, 전문 도메인, 프로필 이미지를 수정한다.")
    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/me")
    fun updateMyProfile(
        @AuthenticationPrincipal userId: UUID?,
        @Valid @RequestBody request: UpdateProfileRequest,
    ): ApiResponse<UserProfileResponse> {
        val id = requireUserId(userId)
        val profile =
            profileUseCase.updateProfile(
                UpdateProfileCommand(
                    userId = id,
                    nickname = request.nickname,
                    domains = request.domains,
                    profileImageUrl = request.profileImageUrl,
                ),
            )
        return ApiResponse.success(UserProfileResponse.from(profile))
    }

    @Operation(summary = "온보딩 완료", description = "사용자의 온보딩을 완료 처리한다.")
    @SecurityRequirement(name = "bearerAuth")
    @PatchMapping("/me/onboarding")
    fun completeOnboarding(
        @AuthenticationPrincipal userId: UUID?,
    ): ApiResponse<UserProfileResponse> {
        val id = requireUserId(userId)
        val profile = profileUseCase.completeOnboarding(id)
        return ApiResponse.success(UserProfileResponse.from(profile))
    }

    @Operation(summary = "회원 탈퇴", description = "계정을 소프트 삭제한다. 30일 grace period 후 완전 삭제된다.")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses(
        value = [
            SwaggerApiResponse(responseCode = "204", description = "탈퇴 성공"),
            SwaggerApiResponse(responseCode = "401", description = "인증 필요"),
        ],
    )
    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun withdrawMe(
        @AuthenticationPrincipal userId: UUID?,
    ): ApiResponse<Nothing> {
        val id = requireUserId(userId)
        withdrawUserUseCase.withdraw(id)
        return ApiResponse.success()
    }

    @Operation(summary = "공개 프로필 조회", description = "다른 사용자의 공개 프로필을 조회한다. 인증 불필요.")
    @GetMapping("/{userId}")
    fun getPublicProfile(
        @PathVariable userId: UUID,
    ): ApiResponse<PublicUserProfileResponse> {
        val profile = profileUseCase.getPublicProfile(UserId(userId))
        return ApiResponse.success(PublicUserProfileResponse.from(profile))
    }

    private fun requireUserId(userId: UUID?): UserId =
        userId?.let { UserId(it) }
            ?: throw BusinessException(AuthErrorCode.UNAUTHORIZED)
}
