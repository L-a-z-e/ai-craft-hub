package com.aicrafthub.auth.adapter.outbound.security.user

import com.aicrafthub.auth.application.port.outbound.user.PasswordEncoder
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Password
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
