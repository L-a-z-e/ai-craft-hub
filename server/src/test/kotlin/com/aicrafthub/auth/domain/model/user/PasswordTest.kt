package com.aicrafthub.auth.domain.model.user

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("Password Value Object")
class PasswordTest {
    @Nested
    @DisplayName("유효한 비밀번호")
    inner class ValidPassword {
        @ParameterizedTest
        @ValueSource(strings = ["Pass1234!", "abcDEF12#", "Str0ng!Pass"])
        fun `should_create_when_validPolicy`(password: String) {
            assertDoesNotThrow { Password(password) }
        }
    }

    @Nested
    @DisplayName("정책 위반")
    inner class PolicyViolation {
        @ParameterizedTest
        @ValueSource(strings = ["short1!"])
        fun `should_throw_when_tooShort`(password: String) {
            assertThrows<IllegalArgumentException> { Password(password) }
        }

        @ParameterizedTest
        @ValueSource(strings = ["12345678!"])
        fun `should_throw_when_noLetter`(password: String) {
            assertThrows<IllegalArgumentException> { Password(password) }
        }

        @ParameterizedTest
        @ValueSource(strings = ["Abcdefgh!"])
        fun `should_throw_when_noDigit`(password: String) {
            assertThrows<IllegalArgumentException> { Password(password) }
        }

        @ParameterizedTest
        @ValueSource(strings = ["Abcdefg1"])
        fun `should_throw_when_noSpecialChar`(password: String) {
            assertThrows<IllegalArgumentException> { Password(password) }
        }
    }
}
