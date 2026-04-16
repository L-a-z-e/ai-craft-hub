package com.aicrafthub.review.application.service

import com.aicrafthub.review.application.port.outbound.usage.SkillUsageLogRepository
import com.aicrafthub.review.application.service.usage.UsageTrackingService
import com.aicrafthub.review.domain.model.usage.SkillUsageLog
import com.aicrafthub.review.domain.model.usage.UsageAction
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("UsageTrackingService")
class UsageTrackingServiceTest {
    private val usageLogRepository = mockk<SkillUsageLogRepository>()
    private lateinit var service: UsageTrackingService

    private val skillId = UUID.randomUUID()
    private val userId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service = UsageTrackingService(usageLogRepository = usageLogRepository)
    }

    @Nested
    @DisplayName("사용 이력 기록")
    inner class RecordUsage {
        @Test
        fun `should_recordUsage_when_validAction`() {
            val logSlot = slot<SkillUsageLog>()
            every { usageLogRepository.save(capture(logSlot)) } answers {
                logSlot.captured.copy(id = 1L)
            }

            service.record(skillId, userId, "VIEW")

            verify { usageLogRepository.save(any()) }
            assertEquals(skillId, logSlot.captured.skillId)
            assertEquals(userId, logSlot.captured.userId)
            assertEquals(UsageAction.VIEW, logSlot.captured.action)
        }

        @Test
        fun `should_recordUsage_when_actionIsLowercase`() {
            val logSlot = slot<SkillUsageLog>()
            every { usageLogRepository.save(capture(logSlot)) } answers {
                logSlot.captured.copy(id = 1L)
            }

            service.record(skillId, userId, "download")

            verify { usageLogRepository.save(any()) }
            assertEquals(UsageAction.DOWNLOAD, logSlot.captured.action)
        }

        @Test
        fun `should_recordUsage_when_userIdIsNull`() {
            val logSlot = slot<SkillUsageLog>()
            every { usageLogRepository.save(capture(logSlot)) } answers {
                logSlot.captured.copy(id = 1L)
            }

            service.record(skillId, null, "VIEW")

            verify { usageLogRepository.save(any()) }
            assertEquals(skillId, logSlot.captured.skillId)
            assertEquals(null, logSlot.captured.userId)
        }

        @Test
        fun `should_handleDuplicate_when_sameAction`() {
            // 동일 액션을 여러 번 기록해도 각각 저장되어야 한다
            val logs = mutableListOf<SkillUsageLog>()
            var idSeq = 1L
            every { usageLogRepository.save(any()) } answers {
                val saved = firstArg<SkillUsageLog>().copy(id = idSeq++)
                logs.add(saved)
                saved
            }

            service.record(skillId, userId, "FORK")
            service.record(skillId, userId, "FORK")

            verify(exactly = 2) { usageLogRepository.save(any()) }
            assertEquals(2, logs.size)
            assertEquals(UsageAction.FORK, logs[0].action)
            assertEquals(UsageAction.FORK, logs[1].action)
        }

        @Test
        fun `should_skipSave_when_actionIsInvalid`() {
            // 유효하지 않은 action이면 저장 없이 조용히 무시한다
            service.record(skillId, userId, "INVALID_ACTION")

            verify(exactly = 0) { usageLogRepository.save(any()) }
        }

        @Test
        fun `should_skipSave_when_actionIsBlank`() {
            service.record(skillId, userId, "")

            verify(exactly = 0) { usageLogRepository.save(any()) }
        }
    }
}
