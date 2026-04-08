package com.aicrafthub.auth.adapter.inbound.web

import com.aicrafthub.auth.adapter.inbound.web.dto.PublicUserProfileResponse
import com.aicrafthub.auth.adapter.inbound.web.dto.UpdateProfileRequest
import com.aicrafthub.auth.adapter.inbound.web.dto.UserProfileResponse
import com.aicrafthub.auth.application.dto.UpdateProfileCommand
import com.aicrafthub.auth.application.port.inbound.ProfileUseCase
import com.aicrafthub.auth.domain.model.AuthErrorCode
import com.aicrafthub.auth.domain.model.UserId
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.domain.model.BusinessException
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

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
