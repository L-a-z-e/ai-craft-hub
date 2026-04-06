package com.aicrafthub.notification.application.port.inbound

import java.util.UUID

/**
 * 이메일 인증 유스케이스.
 */
interface VerifyEmailUseCase {
    fun requestVerification(userId: UUID)

    fun verify(token: String)
}
