package com.aicrafthub.auth.adapter.inbound.web

import com.aicrafthub.auth.adapter.inbound.web.dto.PublicUserProfileResponse
import com.aicrafthub.auth.adapter.inbound.web.dto.UpdateProfileRequest
import com.aicrafthub.auth.adapter.inbound.web.dto.UserProfileResponse
import com.aicrafthub.auth.application.dto.UpdateProfileCommand
import com.aicrafthub.auth.application.port.inbound.ProfileUseCase
import com.aicrafthub.auth.domain.model.UserId
import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val profileUseCase: ProfileUseCase,
) {
    @GetMapping("/me")
    fun getMyProfile(
        @AuthenticationPrincipal userId: UserId,
    ): ApiResponse<UserProfileResponse> {
        val profile = profileUseCase.getProfile(userId)
        return ApiResponse.success(UserProfileResponse.from(profile))
    }

    @PutMapping("/me")
    fun updateMyProfile(
        @AuthenticationPrincipal userId: UserId,
        @Valid @RequestBody request: UpdateProfileRequest,
    ): ApiResponse<UserProfileResponse> {
        val profile =
            profileUseCase.updateProfile(
                UpdateProfileCommand(
                    userId = userId,
                    nickname = request.nickname,
                    domains = request.domains,
                    profileImageUrl = request.profileImageUrl,
                ),
            )
        return ApiResponse.success(UserProfileResponse.from(profile))
    }

    @GetMapping("/{userId}")
    fun getPublicProfile(
        @PathVariable userId: UUID,
    ): ApiResponse<PublicUserProfileResponse> {
        val profile = profileUseCase.getPublicProfile(UserId(userId))
        return ApiResponse.success(PublicUserProfileResponse.from(profile))
    }
}
