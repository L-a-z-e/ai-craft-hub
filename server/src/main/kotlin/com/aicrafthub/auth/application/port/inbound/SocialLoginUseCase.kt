package com.aicrafthub.auth.application.port.inbound

import com.aicrafthub.auth.application.dto.AuthResult
import com.aicrafthub.auth.application.dto.SocialLoginCommand

interface SocialLoginUseCase {
    fun loginOrRegister(command: SocialLoginCommand): AuthResult
}
