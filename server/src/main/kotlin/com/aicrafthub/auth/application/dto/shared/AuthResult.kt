package com.aicrafthub.auth.application.dto.shared

import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId

data class AuthResult(
    val accessToken: String,
    val refreshToken: String,
    val user: AuthenticatedUser,
) {
    companion object {
        fun of(
            accessToken: String,
            refreshToken: String,
            user: User,
        ): AuthResult =
            AuthResult(
                accessToken = accessToken,
                refreshToken = refreshToken,
                user =
                    AuthenticatedUser(
                        id = user.id,
                        email = user.email.value,
                        nickname = user.nickname.value,
                        provider = user.provider,
                    ),
            )
    }
}

data class AuthenticatedUser(
    val id: UserId,
    val email: String,
    val nickname: String,
    val provider: Provider,
)
