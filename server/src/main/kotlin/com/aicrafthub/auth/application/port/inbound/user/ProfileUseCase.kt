package com.aicrafthub.auth.application.port.inbound.user

import com.aicrafthub.auth.application.dto.user.PublicUserProfile
import com.aicrafthub.auth.application.dto.user.UpdateProfileCommand
import com.aicrafthub.auth.application.dto.user.UserProfile
import com.aicrafthub.auth.domain.model.user.UserId

/**
 * 사용자 프로필 조회 및 수정.
 *
 * 인증된 사용자의 상세 프로필과, 다른 사용자의 공개 프로필을 제공한다.
 * 프로필 수정 시 닉네임 중복을 검사한다.
 *
 * @throws com.aicrafthub.auth.domain.exception.UserNotFoundException 존재하지 않는 사용자
 * @throws com.aicrafthub.auth.domain.exception.DuplicateNicknameException 닉네임 중복 (수정 시)
 */
interface ProfileUseCase {
    fun getProfile(userId: UserId): UserProfile

    fun getPublicProfile(userId: UserId): PublicUserProfile

    fun updateProfile(command: UpdateProfileCommand): UserProfile

    fun completeOnboarding(userId: UserId): UserProfile
}
