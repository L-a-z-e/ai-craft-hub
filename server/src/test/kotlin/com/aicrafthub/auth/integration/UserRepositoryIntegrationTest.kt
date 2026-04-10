package com.aicrafthub.auth.integration

import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired

@DisplayName("UserRepository 통합 테스트")
class UserRepositoryIntegrationTest : IntegrationTestBase() {
    @Autowired
    private lateinit var userRepository: UserRepository

    @Test
    fun `should_saveAndFindById_when_emailUser`() {
        val user =
            User.createEmailUser(
                email = Email.of("integration@test.com"),
                nickname = Nickname("inttest"),
                passwordHash = HashedPassword("hashedpw"),
            )
        val saved = userRepository.save(user)

        val found = userRepository.findById(saved.id)
        assertNotNull(found)
        assertEquals("integration@test.com", found!!.email.value)
        assertEquals("inttest", found.nickname.value)
        assertEquals(Provider.EMAIL, found.provider)
    }

    @Test
    fun `should_findByEmail_when_exists`() {
        val user =
            User.createEmailUser(
                email = Email.of("findme@test.com"),
                nickname = Nickname("findme"),
                passwordHash = HashedPassword("hashedpw"),
            )
        userRepository.save(user)

        val found = userRepository.findByEmail(Email.of("findme@test.com"))
        assertNotNull(found)
        assertEquals("findme", found!!.nickname.value)
    }

    @Test
    fun `should_returnNull_when_emailNotFound`() {
        val found = userRepository.findByEmail(Email.of("nonexist@test.com"))
        assertNull(found)
    }

    @Test
    fun `should_existsByEmail_when_registered`() {
        val user =
            User.createEmailUser(
                email = Email.of("exists@test.com"),
                nickname = Nickname("existsuser"),
                passwordHash = HashedPassword("hashedpw"),
            )
        userRepository.save(user)

        assertTrue(userRepository.existsByEmail(Email.of("exists@test.com")))
    }

    @Test
    fun `should_existsByNickname_when_registered`() {
        val user =
            User.createEmailUser(
                email = Email.of("nickcheck@test.com"),
                nickname = Nickname("uniquenick"),
                passwordHash = HashedPassword("hashedpw"),
            )
        userRepository.save(user)

        assertTrue(userRepository.existsByNickname(Nickname("uniquenick")))
    }

    @Test
    fun `should_findByProviderAndProviderId_when_socialUser`() {
        val user =
            User.createSocialUser(
                email = Email.of("kakao@test.com"),
                nickname = Nickname("kakaouser"),
                provider = Provider.KAKAO,
                providerId = "kakao-12345",
            )
        userRepository.save(user)

        val found = userRepository.findByProviderAndProviderId(Provider.KAKAO, "kakao-12345")
        assertNotNull(found)
        assertEquals("kakaouser", found!!.nickname.value)
    }

    @Test
    fun `should_updateLoginFailCount_when_saved`() {
        val user =
            User.createEmailUser(
                email = Email.of("failcount@test.com"),
                nickname = Nickname("failuser"),
                passwordHash = HashedPassword("hashedpw"),
            )
        val saved = userRepository.save(user)

        val updated = saved.incrementLoginFailCount().incrementLoginFailCount()
        userRepository.save(updated)

        val found = userRepository.findById(saved.id)
        assertEquals(2, found!!.loginFailCount)
    }
}
