package com.aicrafthub.auth.application.port.inbound

import com.aicrafthub.auth.application.dto.PublicUserProfile
import com.aicrafthub.auth.application.dto.UpdateProfileCommand
import com.aicrafthub.auth.application.dto.UserProfile
import com.aicrafthub.auth.domain.model.UserId

interface ProfileUseCase {
    fun getProfile(userId: UserId): UserProfile

    fun getPublicProfile(userId: UserId): PublicUserProfile

    fun updateProfile(command: UpdateProfileCommand): UserProfile
}
