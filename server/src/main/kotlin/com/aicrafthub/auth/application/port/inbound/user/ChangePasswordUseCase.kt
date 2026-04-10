package com.aicrafthub.auth.application.port.inbound.user

import com.aicrafthub.auth.application.dto.shared.ChangePasswordCommand

/**
 * 비밀번호 변경.
 *
 * 현재 비밀번호를 검증한 후 새 비밀번호로 교체한다.
 * 소셜 로그인 전용 계정(passwordHash == null)은 변경 불가.
 *
 * @throws com.aicrafthub.auth.domain.exception.UserNotFoundException 존재하지 않는 사용자
 * @throws com.aicrafthub.auth.domain.exception.InvalidPasswordException 현재 비밀번호 불일치
 */
interface ChangePasswordUseCase {
    fun changePassword(command: ChangePasswordCommand)
}
