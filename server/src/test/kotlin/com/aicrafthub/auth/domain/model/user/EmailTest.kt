package com.aicrafthub.auth.domain.model.user

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("Email Value Object")
class EmailTest {
    @Nested
    @DisplayName("유효한 이메일")
    inner class ValidEmail {
        @ParameterizedTest
        @ValueSource(strings = ["user@example.com", "test.user@domain.co.kr", "a@b.cd"])
        fun `should_create_when_validFormat`(email: String) {
            assertDoesNotThrow { Email(email) }
        }
    }

    @Nested
    @DisplayName("유효하지 않은 이메일")
    inner class InvalidEmail {
        @ParameterizedTest
        @ValueSource(strings = ["", "invalid", "@domain.com", "user@", "user@.com", "user@domain", "user @example.com"])
        fun `should_throw_when_invalidFormat`(email: String) {
            assertThrows<IllegalArgumentException> { Email(email) }
        }
    }

    @Nested
    @DisplayName("정규화")
    inner class Normalization {
        @Test
        fun `should_lowercase_and_trim_when_usingFactory`() {
            val email = Email.of("  User@Example.COM  ")
            assert(email.value == "user@example.com")
        }
    }
}
