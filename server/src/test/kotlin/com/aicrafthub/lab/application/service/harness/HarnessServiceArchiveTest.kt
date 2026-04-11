package com.aicrafthub.lab.application.service.harness

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.lab.application.port.outbound.LabSkillInfoPort
import com.aicrafthub.lab.application.port.outbound.LabUserInfoPort
import com.aicrafthub.lab.application.port.outbound.harness.HarnessRepository
import com.aicrafthub.lab.domain.model.harness.Harness
import com.aicrafthub.lab.domain.model.harness.HarnessId
import com.aicrafthub.lab.domain.model.harness.HarnessStatus
import com.aicrafthub.lab.domain.model.shared.LabErrorCode
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@DisplayName("HarnessService.archive() — F45")
class HarnessServiceArchiveTest {
    private val harnessRepository = mockk<HarnessRepository>()
    private val skillInfoPort = mockk<LabSkillInfoPort>()
    private val userInfoPort = mockk<LabUserInfoPort>()
    private lateinit var service: HarnessService

    private val creatorId: UUID = UUID.randomUUID()
    private val otherId: UUID = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service =
            HarnessService(
                harnessRepository = harnessRepository,
                skillInfoPort = skillInfoPort,
                userInfoPort = userInfoPort,
            )
    }

    private fun publishedHarness(): Harness =
        Harness(
            id = HarnessId.generate(),
            creatorId = creatorId,
            name = "발행된 Harness",
            description = null,
            isPublic = true,
            status = HarnessStatus.PUBLISHED,
        )

    @Nested
    @DisplayName("정상 보관")
    inner class SuccessCase {
        @Test
        fun `should_saveArchivedHarness_when_ownerArchivesPublished`() {
            val harness = publishedHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness
            val savedSlot = slot<Harness>()
            every { harnessRepository.save(capture(savedSlot)) } answers { firstArg() }

            service.archive(harness.id.value, creatorId)

            verify(exactly = 1) { harnessRepository.save(any()) }
            assertEquals(HarnessStatus.ARCHIVED, savedSlot.captured.status)
        }
    }

    @Nested
    @DisplayName("오류 케이스")
    inner class ErrorCase {
        @Test
        fun `should_throwPermissionDenied_when_nonOwnerArchives`() {
            val harness = publishedHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness

            val ex =
                assertThrows<BusinessException> {
                    service.archive(harness.id.value, otherId)
                }
            assertEquals(LabErrorCode.HARNESS_PERMISSION_DENIED, ex.errorCode)
        }

        @Test
        fun `should_throwInvalidState_when_archivingDraftHarness`() {
            val harness =
                Harness(
                    id = HarnessId.generate(),
                    creatorId = creatorId,
                    name = "Draft Harness",
                    description = null,
                    status = HarnessStatus.DRAFT,
                )
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness

            val ex =
                assertThrows<BusinessException> {
                    service.archive(harness.id.value, creatorId)
                }
            assertEquals(LabErrorCode.INVALID_HARNESS_STATE, ex.errorCode)
        }

        @Test
        fun `should_throwNotFound_when_harnessDoesNotExist`() {
            val nonExistentId = UUID.randomUUID()
            every { harnessRepository.findById(HarnessId(nonExistentId)) } returns null

            val ex =
                assertThrows<BusinessException> {
                    service.archive(nonExistentId, creatorId)
                }
            assertEquals(LabErrorCode.HARNESS_NOT_FOUND, ex.errorCode)
        }
    }
}
