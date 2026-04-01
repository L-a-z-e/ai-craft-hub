package com.aicrafthub.auth.application.port.inbound

import com.aicrafthub.auth.application.dto.AuthResult
import com.aicrafthub.auth.application.dto.RegisterCommand

interface RegisterUseCase {
    fun register(command: RegisterCommand): AuthResult
}
