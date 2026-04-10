package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.LoginCommand
import com.aicrafthub.auth.application.port.inbound.user.EmailLoginUseCase
import com.aicrafthub.auth.application.port.outbound.user.PasswordEncoder
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.application.service.session.TokenIssuer
import com.aicrafthub.auth.domain.exception.InvalidPasswordException
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.Password
import com.aicrafthub.auth.domain.service.user.UserDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class EmailLoginService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val userDomainService: UserDomainService,
    private val tokenIssuer: TokenIssuer,
) : EmailLoginUseCase {
    override fun login(command: LoginCommand): AuthResult {
        val email = Email.of(command.email)
        // 보안: 사용자 미존재 시에도 "Invalid credentials"로 통일
        val user = userRepository.findByEmail(email) ?: throw InvalidPasswordException()

        userDomainService.validateLoginable(user)

        val password = Password(command.password)
        val hash = user.passwordHash ?: throw InvalidPasswordException()
        if (!passwordEncoder.matches(password, hash)) {
            val updated = userDomainService.recordFailedLogin(user)
            userRepository.save(updated)
            throw InvalidPasswordException()
        }

        val updated = userDomainService.recordSuccessfulLogin(user)
        val savedUser = userRepository.save(updated)

        return tokenIssuer.issue(savedUser)
    }
}
