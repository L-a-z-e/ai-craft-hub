package com.aicrafthub.auth.application.port.outbound.user

import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId

interface UserRepository {
    fun save(user: User): User

    fun findById(id: UserId): User?

    fun findByEmail(email: Email): User?

    fun findByProviderAndProviderId(
        provider: Provider,
        providerId: String,
    ): User?

    fun existsByEmail(email: Email): Boolean

    fun existsByNickname(nickname: Nickname): Boolean
}
