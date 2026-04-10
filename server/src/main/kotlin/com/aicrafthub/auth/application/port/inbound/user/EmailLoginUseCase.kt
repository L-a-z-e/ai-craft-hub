package com.aicrafthub.auth.application.port.inbound.user

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.LoginCommand

/**
 * 이메일 기반 로그인.
 *
 * 이메일/비밀번호를 검증하고, 로그인 실패 횟수를 관리한다.
 * 5회 연속 실패 시 15분간 계정을 잠금한다.
 *
 * @throws com.aicrafthub.auth.domain.exception.InvalidPasswordException 잘못된 비밀번호
 * @throws com.aicrafthub.auth.domain.exception.AccountLockedException 계정 잠김
 * @throws com.aicrafthub.auth.domain.exception.UserNotFoundException 존재하지 않는 사용자
 */
interface EmailLoginUseCase {
    fun login(command: LoginCommand): AuthResult
}
