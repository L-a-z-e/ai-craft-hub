package com.aicrafthub.auth.adapter.outbound.persistence.user

import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.exception.DuplicateEmailException
import com.aicrafthub.auth.domain.exception.DuplicateNicknameException
import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

/**
 * UserRepository Adapter.
 * users + user_profiles + user_auth_state + user_roles 테이블에 복합 저장/조회한다.
 */
@Repository
class UserRepositoryAdapter(
    private val userJpaRepository: UserJpaRepository,
    private val profileJpaRepository: UserProfileJpaRepository,
    private val authStateJpaRepository: UserAuthStateJpaRepository,
    private val userRoleJpaRepository: UserRoleJpaRepository,
    private val roleJpaRepository: RoleJpaRepository,
    private val userMapper: UserMapper,
) : UserRepository {
    @Transactional
    override fun save(user: User): User {
        val entitySet = with(userMapper) { user.toJpaEntity() }
        val savedUser =
            try {
                userJpaRepository.save(entitySet.user)
            } catch (e: DataIntegrityViolationException) {
                val msg = e.message ?: throw e
                when {
                    msg.contains("users_email_key") || (msg.contains("uk_") && msg.contains("email")) ->
                        throw DuplicateEmailException(user.email.value)
                    else -> throw e
                }
            }

        // 기존 profile이 있으면 그 id를 유지해야 UPDATE가 된다 (id=0L이면 JPA가 INSERT로 처리)
        val existingProfileId = profileJpaRepository.findByUserId(savedUser.id)?.id ?: 0L
        val profileToSave =
            UserProfileJpaEntity(
                id = existingProfileId,
                userId = savedUser.id,
                publicId = entitySet.profile.publicId,
                nickname = entitySet.profile.nickname,
                profileImageUrl = entitySet.profile.profileImageUrl,
                bio = entitySet.profile.bio,
                reputationScore = entitySet.profile.reputationScore,
                onboardingCompleted = entitySet.profile.onboardingCompleted,
                followerCount = entitySet.profile.followerCount,
                followingCount = entitySet.profile.followingCount,
                updatedAt = entitySet.profile.updatedAt,
            )
        val savedProfile =
            try {
                profileJpaRepository.save(profileToSave)
            } catch (e: DataIntegrityViolationException) {
                val msg = e.message ?: throw e
                when {
                    msg.contains("user_profiles_nickname_key") || (msg.contains("uk_") && msg.contains("nickname")) ->
                        throw DuplicateNicknameException(user.nickname.value)
                    else -> throw e
                }
            }

        // 수동 PK 엔티티(UserAuthStateJpaEntity)는 isNew 플래그로 INSERT/UPDATE를 명시적으로 분기
        val isNewAuthState = !authStateJpaRepository.existsById(savedUser.id)
        val authStateToSave =
            UserAuthStateJpaEntity(
                userId = savedUser.id,
                loginFailCount = entitySet.authState.loginFailCount,
                lockedUntil = entitySet.authState.lockedUntil,
                emailVerified = entitySet.authState.emailVerified,
                updatedAt = entitySet.authState.updatedAt,
                isNew = isNewAuthState,
            )
        val savedAuthState = authStateJpaRepository.save(authStateToSave)

        // user_roles: 기존 역할을 모두 삭제 후 재삽입 (역할 변경 처리)
        val roleNames = saveUserRoles(savedUser.id, entitySet.roleNames)

        return with(userMapper) { UserEntitySet(savedUser, savedProfile, savedAuthState, roleNames).toDomain() }
    }

    override fun findById(id: UserId): User? {
        val user = userJpaRepository.findByPublicId(id.value) ?: return null
        return loadEntitySet(user)
    }

    override fun findByEmail(email: Email): User? {
        val user = userJpaRepository.findByEmail(email.value) ?: return null
        return loadEntitySet(user)
    }

    override fun findByProviderAndProviderId(
        provider: Provider,
        providerId: String,
    ): User? {
        val user = userJpaRepository.findByProviderAndProviderId(provider.name, providerId) ?: return null
        return loadEntitySet(user)
    }

    override fun existsByEmail(email: Email): Boolean = userJpaRepository.existsByEmail(email.value)

    override fun existsByNickname(nickname: Nickname): Boolean = profileJpaRepository.existsByNickname(nickname.value)

    private fun loadEntitySet(user: UserJpaEntity): User? {
        val profile = profileJpaRepository.findByUserId(user.id) ?: return null
        val authState = authStateJpaRepository.findById(user.id).orElse(null) ?: return null
        val roleNames = loadRoleNames(user.id)
        return with(userMapper) { UserEntitySet(user, profile, authState, roleNames).toDomain() }
    }

    private fun loadRoleNames(userId: Long): Set<String> {
        val userRoles = userRoleJpaRepository.findByIdUserId(userId)
        if (userRoles.isEmpty()) return emptySet()
        val roleIds = userRoles.map { it.id.roleId }
        return roleJpaRepository.findAllById(roleIds).map { it.name }.toSet()
    }

    private fun saveUserRoles(
        userId: Long,
        roleNames: Set<String>,
    ): Set<String> {
        // 기존 역할 삭제
        userRoleJpaRepository.deleteByUserId(userId)

        // roles 테이블에서 name으로 id 조회 후 user_roles에 삽입
        val roleEntities = roleJpaRepository.findAllByNameIn(roleNames).associateBy { it.name }
        val newUserRoles =
            roleNames.mapNotNull { name ->
                val role = roleEntities[name] ?: return@mapNotNull null
                UserRoleJpaEntity(id = UserRoleId(userId = userId, roleId = role.id))
            }
        userRoleJpaRepository.saveAll(newUserRoles)

        return roleNames
    }
}
