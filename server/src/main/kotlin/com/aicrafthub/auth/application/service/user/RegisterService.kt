package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.application.port.outbound.user.PasswordEncoder
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.application.service.session.TokenIssuer
import com.aicrafthub.auth.domain.exception.DuplicateEmailException
import com.aicrafthub.auth.domain.exception.DuplicateNicknameException
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.Password
import com.aicrafthub.auth.domain.model.user.User
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class RegisterService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val tokenIssuer: TokenIssuer,
) : RegisterUseCase {
    override fun register(command: RegisterCommand): AuthResult {
        val email = Email.of(command.email)
        val password = Password(command.password)
        val nickname = Nickname(command.nickname)

        if (userRepository.existsByEmail(email)) {
            throw DuplicateEmailException(email.value)
        }
        if (userRepository.existsByNickname(nickname)) {
            throw DuplicateNicknameException(nickname.value)
        }

        val hashedPassword = passwordEncoder.encode(password)
        val user = User.createEmailUser(email, nickname, hashedPassword)
        val savedUser = userRepository.save(user)

        return tokenIssuer.issue(savedUser)
    }
}
