package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.port.inbound.user.WithdrawUserUseCase
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.exception.UserNotFoundException
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.auth.domain.model.user.UserStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 회원 탈퇴 서비스.
 * status를 DELETED로 변경하고 30일 grace period를 설정한다.
 */
@Service
@Transactional
class WithdrawUserService(
    private val userRepository: UserRepository,
) : WithdrawUserUseCase {
    override fun withdraw(userId: UserId) {
        val user = userRepository.findById(userId) ?: throw UserNotFoundException()
        if (user.status == UserStatus.DELETED || user.status == UserStatus.WITHDRAWN) {
            throw UserNotFoundException()
        }
        val withdrawn = user.withdraw()
        userRepository.save(withdrawn)
    }
}
