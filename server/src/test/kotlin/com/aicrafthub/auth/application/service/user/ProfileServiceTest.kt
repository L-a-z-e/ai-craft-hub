package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.dto.user.UpdateProfileCommand
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.exception.DuplicateNicknameException
import com.aicrafthub.auth.domain.exception.UserNotFoundException
import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.common.application.port.SubscriptionTierPort
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("ProfileService")
class ProfileServiceTest {
    private val userRepository = mockk<UserRepository>()
    private val subscriptionTierPort = mockk<SubscriptionTierPort>()
    private lateinit var service: ProfileService
    private val testUserId = UserId.generate()

    @BeforeEach
    fun setUp() {
        service = ProfileService(userRepository, subscriptionTierPort)
        every { subscriptionTierPort.getTierName(any()) } returns "FREE"
    }

    @Test
    fun `should_returnProfile_when_userExists`() {
        every { userRepository.findById(testUserId) } returns createTestUser()

        val profile = service.getProfile(testUserId)

        assertEquals("test@example.com", profile.email)
        assertEquals("testuser", profile.nickname)
    }

    @Test
    fun `should_throw_when_userNotFound`() {
        every { userRepository.findById(testUserId) } returns null

        assertThrows<UserNotFoundException> { service.getProfile(testUserId) }
    }

    @Test
    fun `should_updateNickname_when_notDuplicate`() {
        val command = UpdateProfileCommand(userId = testUserId, nickname = "newnick")

        every { userRepository.findById(testUserId) } returns createTestUser()
        every { userRepository.existsByNickname(Nickname("newnick")) } returns false
        every { userRepository.save(any()) } answers { firstArg() }

        val profile = service.updateProfile(command)

        assertEquals("newnick", profile.nickname)
    }

    @Test
    fun `should_throw_when_duplicateNickname`() {
        val command = UpdateProfileCommand(userId = testUserId, nickname = "dupnick")

        every { userRepository.findById(testUserId) } returns createTestUser()
        every { userRepository.existsByNickname(Nickname("dupnick")) } returns true

        assertThrows<DuplicateNicknameException> { service.updateProfile(command) }
    }

    @Test
    fun `should_returnPublicProfile_when_userExists`() {
        every { userRepository.findById(testUserId) } returns createTestUser()

        val profile = service.getPublicProfile(testUserId)

        assertEquals("testuser", profile.nickname)
    }

    private fun createTestUser(): User =
        User(
            id = testUserId,
            email = Email.of("test@example.com"),
            nickname = Nickname("testuser"),
            provider = Provider.EMAIL,
            passwordHash = HashedPassword("hashed"),
            domains = listOf("AI"),
        )
}
