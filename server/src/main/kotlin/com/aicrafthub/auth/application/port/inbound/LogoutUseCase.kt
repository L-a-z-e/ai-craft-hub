package com.aicrafthub.auth.application.port.inbound

import com.aicrafthub.auth.application.dto.LogoutCommand

interface LogoutUseCase {
    fun logout(command: LogoutCommand)
}
