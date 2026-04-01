package com.aicrafthub.auth.application.port.outbound

import com.aicrafthub.auth.domain.model.HashedPassword
import com.aicrafthub.auth.domain.model.Password

interface PasswordEncoder {
    fun encode(password: Password): HashedPassword

    fun matches(
        password: Password,
        hashedPassword: HashedPassword,
    ): Boolean
}
