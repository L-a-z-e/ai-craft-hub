package com.aicrafthub.auth.application.port.inbound.user

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.RegisterCommand

/**
 * 이메일 기반 회원가입.
 *
 * 이메일/닉네임 중복을 검사하고, 비밀번호를 해싱한 뒤 사용자를 생성한다.
 * 생성 완료 시 JWT access/refresh 토큰을 발급한다.
 *
 * @throws com.aicrafthub.auth.domain.exception.DuplicateEmailException 이미 등록된 이메일
 * @throws com.aicrafthub.auth.domain.exception.DuplicateNicknameException 이미 사용 중인 닉네임
 */
interface RegisterUseCase {
    fun register(command: RegisterCommand): AuthResult
}
