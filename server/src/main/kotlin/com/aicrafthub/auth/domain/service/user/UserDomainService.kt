package com.aicrafthub.auth.domain.service.user

import com.aicrafthub.auth.domain.exception.AccountLockedException
import com.aicrafthub.auth.domain.exception.UserNotFoundException
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserStatus
import java.time.Instant

/**
 * 사용자 도메인 서비스. 로그인 시도 관리(잠금/해제) 로직을 담당한다.
 * 순수 도메인 로직만 포함하며 프레임워크 의존성이 없다.
 */
class UserDomainService {
    /**
     * 로그인 가능한 계정 상태인지 확인한다.
     * DELETED, WITHDRAWN 상태는 접근 불가(NotFound 처리), 잠금 상태는 AccountLocked 처리.
     */
    fun validateLoginable(user: User) {
        if (user.status == UserStatus.DELETED || user.status == UserStatus.WITHDRAWN) {
            throw UserNotFoundException()
        }
        if (user.isLocked()) {
            throw AccountLockedException(user.lockedUntil!!)
        }
    }

    /**
     * 로그인 시도 전 잠금 상태를 확인한다.
     * @throws AccountLockedException 계정이 잠긴 경우
     */
    fun validateNotLocked(user: User) {
        if (user.isLocked()) {
            throw AccountLockedException(user.lockedUntil!!)
        }
    }

    /**
     * 로그인 실패를 기록한다.
     * 최대 시도 횟수 도달 시 계정을 잠근다.
     */
    fun recordFailedLogin(user: User): User {
        val updated = user.incrementLoginFailCount()
        return if (updated.loginFailCount >= User.MAX_LOGIN_ATTEMPTS) {
            updated.lock(Instant.now().plus(User.LOCK_DURATION))
        } else {
            updated
        }
    }

    /**
     * 로그인 성공 시 실패 횟수를 초기화한다.
     */
    fun recordSuccessfulLogin(user: User): User = if (user.loginFailCount > 0) user.resetLoginFailCount() else user
}
