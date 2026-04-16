package com.aicrafthub.review.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.review.application.dto.report.CreateReportCommand
import com.aicrafthub.review.application.port.outbound.SkillOwnershipPort
import com.aicrafthub.review.application.port.outbound.report.SkillReportRepository
import com.aicrafthub.review.application.service.report.ReportService
import com.aicrafthub.review.domain.model.report.ReportId
import com.aicrafthub.review.domain.model.report.ReportReason
import com.aicrafthub.review.domain.model.report.ReportStatus
import com.aicrafthub.review.domain.model.report.SkillReport
import com.aicrafthub.review.domain.model.shared.ReviewErrorCode
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("ReportService")
class ReportServiceTest {
    private val reportRepository = mockk<SkillReportRepository>()
    private val skillOwnershipPort = mockk<SkillOwnershipPort>()
    private lateinit var service: ReportService

    private val skillId = UUID.randomUUID()
    private val reporterId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service =
            ReportService(
                reportRepository = reportRepository,
                skillOwnershipPort = skillOwnershipPort,
            )
    }

    @Nested
    @DisplayName("신고 생성")
    inner class CreateReport {
        @Test
        fun `should_createReport_when_validRequest`() {
            val command = createReportCommand()
            val saved = createTestReport()

            every { skillOwnershipPort.isPublished(skillId) } returns true
            every { reportRepository.save(any()) } returns saved

            val result = service.execute(command)

            assertEquals(saved.id.value, result.id)
            assertEquals(skillId, result.skillId)
            assertEquals(ReportReason.SPAM.name, result.reason)
            verify { reportRepository.save(any()) }
        }

        @Test
        fun `should_throw_when_skillNotPublished`() {
            val command = createReportCommand()

            every { skillOwnershipPort.isPublished(skillId) } returns false

            val ex = assertThrows<BusinessException> { service.execute(command) }
            assertEquals(ReviewErrorCode.SKILL_NOT_PUBLISHED.code, ex.errorCode.code)
        }

        @Test
        fun `should_throw_when_invalidReportReason`() {
            val command = createReportCommand(reason = "INVALID_REASON")

            every { skillOwnershipPort.isPublished(skillId) } returns true

            val ex = assertThrows<BusinessException> { service.execute(command) }
            assertEquals(ReviewErrorCode.INVALID_REPORT_REASON.code, ex.errorCode.code)
        }

        @Test
        fun `should_createReport_when_reasonIsCaseInsensitive`() {
            // reason 은 uppercase() 처리되므로 소문자도 허용
            val command = createReportCommand(reason = "spam")
            val saved = createTestReport()

            every { skillOwnershipPort.isPublished(skillId) } returns true
            every { reportRepository.save(any()) } returns saved

            val result = service.execute(command)

            assertEquals(ReportReason.SPAM.name, result.reason)
        }
    }

    // --- 헬퍼 ---

    private fun createReportCommand(
        reporterId: UUID = this.reporterId,
        skillId: UUID = this.skillId,
        reason: String = "SPAM",
        description: String? = "스팸 신고입니다",
    ) = CreateReportCommand(reporterId, skillId, reason, description)

    private fun createTestReport(
        id: UUID = UUID.randomUUID(),
        reporterId: UUID = this.reporterId,
        skillId: UUID = this.skillId,
        reason: ReportReason = ReportReason.SPAM,
        description: String? = "스팸 신고입니다",
    ) = SkillReport(
        id = ReportId(id),
        reporterId = reporterId,
        skillId = skillId,
        reason = reason,
        description = description,
        status = ReportStatus.PENDING,
        createdAt = Instant.now(),
        updatedAt = Instant.now(),
    )
}
