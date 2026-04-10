package com.aicrafthub.auth.application.service

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.RegisterUseCase
import com.aicrafthub.auth.application.port.outbound.PasswordEncoder
import com.aicrafthub.auth.application.port.outbound.UserRepository
import com.aicrafthub.auth.domain.exception.DuplicateEmailException
import com.aicrafthub.auth.domain.exception.DuplicateNicknameException
import com.aicrafthub.auth.domain.model.Email
import com.aicrafthub.auth.domain.model.Nickname
import com.aicrafthub.auth.domain.model.Password
import com.aicrafthub.auth.domain.model.User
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
