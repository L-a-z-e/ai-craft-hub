package com.aicrafthub.auth.adapter.outbound.persistence

import com.aicrafthub.auth.application.port.outbound.UserRepository
import com.aicrafthub.auth.domain.exception.DuplicateEmailException
import com.aicrafthub.auth.domain.exception.DuplicateNicknameException
import com.aicrafthub.auth.domain.model.Email
import com.aicrafthub.auth.domain.model.Nickname
import com.aicrafthub.auth.domain.model.Provider
import com.aicrafthub.auth.domain.model.User
import com.aicrafthub.auth.domain.model.UserId
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Repository

@Repository
class UserRepositoryAdapter(
    private val jpaRepository: UserJpaRepository,
) : UserRepository {
    override fun save(user: User): User {
        val entity = user.toJpaEntity()
        return try {
            jpaRepository.save(entity).toDomain()
        } catch (e: DataIntegrityViolationException) {
            val msg = e.message ?: throw e
            when {
                msg.contains("users_email_key") || msg.contains("uk_") && msg.contains("email") ->
                    throw DuplicateEmailException(user.email.value)
                msg.contains("users_nickname_key") || msg.contains("uk_") && msg.contains("nickname") ->
                    throw DuplicateNicknameException(user.nickname.value)
                else -> throw e
            }
        }
    }

    override fun findById(id: UserId): User? = jpaRepository.findById(id.value).orElse(null)?.toDomain()

    override fun findByEmail(email: Email): User? = jpaRepository.findByEmail(email.value)?.toDomain()

    override fun findByProviderAndProviderId(
        provider: Provider,
        providerId: String,
    ): User? = jpaRepository.findByProviderAndProviderId(provider.name, providerId)?.toDomain()

    override fun existsByEmail(email: Email): Boolean = jpaRepository.existsByEmail(email.value)

    override fun existsByNickname(nickname: Nickname): Boolean = jpaRepository.existsByNickname(nickname.value)
}
