package com.aicrafthub.auth.application.port.outbound

import com.aicrafthub.auth.domain.model.Email
import com.aicrafthub.auth.domain.model.Nickname
import com.aicrafthub.auth.domain.model.Provider
import com.aicrafthub.auth.domain.model.User
import com.aicrafthub.auth.domain.model.UserId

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
