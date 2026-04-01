package com.aicrafthub.auth.application.port.inbound

import com.aicrafthub.auth.application.dto.AuthResult
import com.aicrafthub.auth.application.dto.RefreshCommand

interface RefreshTokenUseCase {
    fun refresh(command: RefreshCommand): AuthResult
}
