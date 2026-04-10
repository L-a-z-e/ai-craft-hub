package com.aicrafthub.auth.application.port.inbound.user

import com.aicrafthub.auth.domain.model.user.UserId

/**
 * 회원 탈퇴 (소프트 삭제).
 *
 * User의 status를 DELETED로 변경하고 deactivated_at, deletion_scheduled_at을 설정한다.
 * grace period: 30일 후 완전 삭제 예정.
 *
 * @throws com.aicrafthub.auth.domain.exception.UserNotFoundException 존재하지 않는 사용자
 */
interface WithdrawUserUseCase {
    fun withdraw(userId: UserId)
}
