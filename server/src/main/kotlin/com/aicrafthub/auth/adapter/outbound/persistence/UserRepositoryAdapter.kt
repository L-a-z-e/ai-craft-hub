package com.aicrafthub.auth.adapter.outbound.persistence

import com.aicrafthub.auth.application.port.outbound.UserRepository
import com.aicrafthub.auth.domain.model.Email
import com.aicrafthub.auth.domain.model.Nickname
import com.aicrafthub.auth.domain.model.Provider
import com.aicrafthub.auth.domain.model.User
import com.aicrafthub.auth.domain.model.UserId
import org.springframework.stereotype.Repository

@Repository
class UserRepositoryAdapter(
    private val jpaRepository: UserJpaRepository,
) : UserRepository {
    override fun save(user: User): User {
        val entity = user.toJpaEntity()
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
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
