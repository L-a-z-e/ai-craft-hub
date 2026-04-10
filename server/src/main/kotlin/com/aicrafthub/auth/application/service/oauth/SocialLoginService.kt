package com.aicrafthub.auth.application.service.oauth

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.SocialLoginCommand
import com.aicrafthub.auth.application.port.inbound.oauth.SocialLoginUseCase
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.application.service.session.TokenIssuer
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class SocialLoginService(
    private val userRepository: UserRepository,
    private val tokenIssuer: TokenIssuer,
) : SocialLoginUseCase {
    override fun loginOrRegister(command: SocialLoginCommand): AuthResult {
        val existingUser =
            userRepository.findByProviderAndProviderId(
                command.provider,
                command.providerId,
            )

        val user =
            if (existingUser != null) {
                val updated =
                    existingUser.syncSocialProfile(
                        nickname = Nickname(command.nickname),
                        profileImageUrl = command.profileImageUrl,
                    )
                userRepository.save(updated)
            } else {
                val email =
                    command.email?.let { Email.of(it) }
                        ?: Email.of("${command.provider.name.lowercase()}_${command.providerId}@noemail.aicrafthub.com")

                val newUser =
                    User.createSocialUser(
                        email = email,
                        nickname = Nickname(command.nickname),
                        provider = command.provider,
                        providerId = command.providerId,
                        profileImageUrl = command.profileImageUrl,
                    )
                userRepository.save(newUser)
            }

        return tokenIssuer.issue(user)
    }
}
