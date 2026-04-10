package com.aicrafthub.auth.application.port.outbound.user

import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Password

interface PasswordEncoder {
    fun encode(password: Password): HashedPassword

    fun matches(
        password: Password,
        hashedPassword: HashedPassword,
    ): Boolean
}
