package com.aicrafthub.auth.adapter.outbound.security

import com.aicrafthub.auth.application.port.outbound.PasswordEncoder
import com.aicrafthub.auth.domain.model.HashedPassword
import com.aicrafthub.auth.domain.model.Password
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.stereotype.Component

@Component
class BcryptPasswordEncoderAdapter : PasswordEncoder {
    private val encoder = BCryptPasswordEncoder()

    override fun encode(password: Password): HashedPassword = HashedPassword(encoder.encode(password.value)!!)

    override fun matches(
        password: Password,
        hashedPassword: HashedPassword,
    ): Boolean = encoder.matches(password.value, hashedPassword.value)
}
