package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.dto.user.PublicUserProfile
import com.aicrafthub.auth.application.dto.user.UpdateProfileCommand
import com.aicrafthub.auth.application.dto.user.UserProfile
import com.aicrafthub.auth.application.port.inbound.user.ProfileUseCase
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.exception.DuplicateNicknameException
import com.aicrafthub.auth.domain.exception.UserNotFoundException
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.auth.domain.model.user.UserStatus
import com.aicrafthub.auth.domain.model.user.UserTier
import com.aicrafthub.common.application.port.SubscriptionTierPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class ProfileService(
    private val userRepository: UserRepository,
    private val subscriptionTierPort: SubscriptionTierPort,
) : ProfileUseCase {
    override fun getProfile(userId: UserId): UserProfile {
        val user = findUserOrThrow(userId)
        return toUserProfile(user)
    }

    override fun getPublicProfile(userId: UserId): PublicUserProfile {
        val user = findUserOrThrow(userId)
        val tier = resolveTier(user)
        return PublicUserProfile(
            id = user.id,
            nickname = user.nickname.value,
            profileImageUrl = user.profileImageUrl,
            domains = user.domains,
            reputationScore = user.reputationScore,
            roles = user.roles,
            tier = tier,
        )
    }

    @Transactional
    override fun updateProfile(command: UpdateProfileCommand): UserProfile {
        val user = findUserOrThrow(command.userId)

        val newNickname = command.nickname?.let { Nickname(it) }
        if (newNickname != null && newNickname != user.nickname) {
            if (userRepository.existsByNickname(newNickname)) {
                throw DuplicateNicknameException(newNickname.value)
            }
        }

        val updated =
            user.updateProfile(
                nickname = newNickname ?: user.nickname,
                domains = command.domains ?: user.domains,
                profileImageUrl = command.profileImageUrl ?: user.profileImageUrl,
            )
        val saved = userRepository.save(updated)

        return toUserProfile(saved)
    }

    @Transactional
    override fun completeOnboarding(userId: UserId): UserProfile {
        val user = findUserOrThrow(userId)
        if (user.onboardingCompleted) return toUserProfile(user)
        val updated = user.completeOnboarding()
        val saved = userRepository.save(updated)
        return toUserProfile(saved)
    }

    private fun findUserOrThrow(userId: UserId): User {
        val user = userRepository.findById(userId) ?: throw UserNotFoundException()
        if (user.status == UserStatus.DELETED || user.status == UserStatus.WITHDRAWN) {
            throw UserNotFoundException()
        }
        return user
    }

    private fun resolveTier(user: User): UserTier =
        runCatching {
            UserTier.valueOf(subscriptionTierPort.getTierName(user.id.value))
        }.getOrDefault(UserTier.FREE)

    private fun toUserProfile(user: User): UserProfile {
        val tier = resolveTier(user)
        return UserProfile(
            id = user.id,
            email = user.email.value,
            nickname = user.nickname.value,
            provider = user.provider,
            profileImageUrl = user.profileImageUrl,
            domains = user.domains,
            reputationScore = user.reputationScore,
            onboardingCompleted = user.onboardingCompleted,
            emailVerified = user.emailVerified,
            roles = user.roles,
            tier = tier,
            createdAt = user.createdAt,
        )
    }
}
