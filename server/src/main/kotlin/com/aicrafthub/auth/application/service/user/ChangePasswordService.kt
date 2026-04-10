package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.dto.shared.ChangePasswordCommand
import com.aicrafthub.auth.application.port.inbound.user.ChangePasswordUseCase
import com.aicrafthub.auth.application.port.outbound.user.PasswordEncoder
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.exception.InvalidPasswordException
import com.aicrafthub.auth.domain.exception.UserNotFoundException
import com.aicrafthub.auth.domain.model.user.Password
import com.aicrafthub.auth.domain.model.user.UserStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 비밀번호 변경 서비스.
 * 현재 비밀번호를 검증한 후 새 비밀번호로 교체한다.
 * 소셜 로그인 전용 계정(passwordHash == null)은 변경 불가.
 */
@Service
@Transactional
class ChangePasswordService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
) : ChangePasswordUseCase {
    override fun changePassword(command: ChangePasswordCommand) {
        val user = userRepository.findById(command.userId) ?: throw UserNotFoundException()
        if (user.status == UserStatus.DELETED || user.status == UserStatus.WITHDRAWN) {
            throw UserNotFoundException()
        }

        val currentHash = user.passwordHash ?: throw InvalidPasswordException()
        if (!passwordEncoder.matches(Password(command.currentPassword), currentHash)) {
            throw InvalidPasswordException()
        }

        val newHash = passwordEncoder.encode(Password(command.newPassword))
        val updated = user.changePassword(newHash)
        userRepository.save(updated)
    }
}
