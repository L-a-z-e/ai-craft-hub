package com.aicrafthub.auth.domain.model.user

import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

@DisplayName("Nickname Value Object")
class NicknameTest {
    @Nested
    @DisplayName("유효한 닉네임")
    inner class ValidNickname {
        @ParameterizedTest
        @ValueSource(strings = ["ab", "닉네임", "user_123", "한글영문mix", "aaaaaaaaaaaaaaaaaaaa"])
        fun `should_create_when_validFormat`(nickname: String) {
            assertDoesNotThrow { Nickname(nickname) }
        }
    }

    @Nested
    @DisplayName("길이 제한")
    inner class LengthLimit {
        @ParameterizedTest
        @ValueSource(strings = ["a"])
        fun `should_throw_when_tooShort`(nickname: String) {
            assertThrows<IllegalArgumentException> { Nickname(nickname) }
        }

        @ParameterizedTest
        @ValueSource(strings = ["aaaaaaaaaaaaaaaaaaaaa"])
        fun `should_throw_when_tooLong`(nickname: String) {
            assertThrows<IllegalArgumentException> { Nickname(nickname) }
        }
    }

    @Nested
    @DisplayName("허용 문자")
    inner class AllowedChars {
        @ParameterizedTest
        @ValueSource(strings = ["user name", "user@name", "user-name", "user.name", "user!"])
        fun `should_throw_when_invalidChars`(nickname: String) {
            assertThrows<IllegalArgumentException> { Nickname(nickname) }
        }
    }
}
