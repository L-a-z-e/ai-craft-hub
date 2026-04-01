package com.aicrafthub.auth.application.port.inbound

import com.aicrafthub.auth.application.dto.AuthResult
import com.aicrafthub.auth.application.dto.LoginCommand

interface EmailLoginUseCase {
    fun login(command: LoginCommand): AuthResult
}
