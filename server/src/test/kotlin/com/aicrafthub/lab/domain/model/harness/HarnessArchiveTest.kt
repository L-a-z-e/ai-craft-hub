package com.aicrafthub.lab.domain.model.harness

import com.aicrafthub.lab.domain.model.harness.HarnessStatus.ARCHIVED
import com.aicrafthub.lab.domain.model.harness.HarnessStatus.DRAFT
import com.aicrafthub.lab.domain.model.harness.HarnessStatus.PUBLISHED
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@DisplayName("Harness.archive() — F45 ARCHIVE 상태 전이")
class HarnessArchiveTest {
    private val creatorId: UUID = UUID.randomUUID()

    private fun publishedHarness(): Harness =
        Harness(
            id = HarnessId.generate(),
            creatorId = creatorId,
            name = "테스트 Harness",
            description = null,
            isPublic = true,
            status = PUBLISHED,
        )

    @Nested
    @DisplayName("PUBLISHED → ARCHIVED 전이")
    inner class ValidTransition {
        @Test
        fun `should_returnArchivedHarness_when_statusIsPublished`() {
            val harness = publishedHarness()

            val archived = harness.archive()

            assertEquals(ARCHIVED, archived.status)
            assertFalse(archived.isPublic, "보관 후 isPublic은 false여야 한다")
            assertEquals(harness.id, archived.id)
            assertEquals(harness.creatorId, archived.creatorId)
        }
    }

    @Nested
    @DisplayName("비정상 전이 차단")
    inner class InvalidTransition {
        @Test
        fun `should_throwIllegalStateException_when_statusIsDraft`() {
            val harness =
                Harness(
                    id = HarnessId.generate(),
                    creatorId = creatorId,
                    name = "Draft Harness",
                    description = null,
                    status = DRAFT,
                )

            assertThrows<IllegalStateException> {
                harness.archive()
            }
        }

        @Test
        fun `should_throwIllegalStateException_when_statusIsAlreadyArchived`() {
            val harness =
                Harness(
                    id = HarnessId.generate(),
                    creatorId = creatorId,
                    name = "Archived Harness",
                    description = null,
                    status = ARCHIVED,
                )

            assertThrows<IllegalStateException> {
                harness.archive()
            }
        }
    }
}
