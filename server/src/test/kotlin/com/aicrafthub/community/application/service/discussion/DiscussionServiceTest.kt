package com.aicrafthub.community.application.service.discussion

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.community.application.port.outbound.CommunitySkillInfoPort
import com.aicrafthub.community.application.port.outbound.CommunityUserInfoPort
import com.aicrafthub.community.application.port.outbound.discussion.DiscussionRepository
import com.aicrafthub.community.domain.model.discussion.Discussion
import com.aicrafthub.community.domain.model.discussion.DiscussionId
import com.aicrafthub.community.domain.model.shared.CommunityErrorCode
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.context.ApplicationEventPublisher
import java.util.UUID

@DisplayName("DiscussionService")
class DiscussionServiceTest {
    private val discussionRepository = mockk<DiscussionRepository>()
    private val skillInfoPort = mockk<CommunitySkillInfoPort>()
    private val userInfoPort = mockk<CommunityUserInfoPort>()
    private val eventPublisher = mockk<ApplicationEventPublisher>()
    private lateinit var service: DiscussionService

    private val skillId = UUID.randomUUID()
    private val authorId = UUID.randomUUID()
    private val skillAuthorId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service =
            DiscussionService(
                discussionRepository = discussionRepository,
                skillInfoPort = skillInfoPort,
                userInfoPort = userInfoPort,
                eventPublisher = eventPublisher,
            )
        every { userInfoPort.getNickname(any()) } returns "작성자"
        justRun { eventPublisher.publishEvent(any<Any>()) }
    }

    @Nested
    @DisplayName("대댓글 무한 중첩 (F43)")
    inner class NestedReplies {
        @Test
        fun `should_createReply_with_depth1_when_parentIsQuestion`() {
            val question = Discussion.createQuestion(skillId, authorId, "질문 제목", "질문 내용")
            every { discussionRepository.findById(question.id) } returns question
            every { discussionRepository.save(any()) } answers { firstArg() }
            every { skillInfoPort.getAuthorId(skillId) } returns skillAuthorId

            val result = service.createReply(skillId, question.id.value, authorId, "답변 내용")

            assertEquals(1, result.depth)
        }

        @Test
        fun `should_createNestedReply_with_depth2_when_parentIsReply`() {
            // 질문의 직접 답변(depth=1)에 대한 대댓글(depth=2)
            val question = Discussion.createQuestion(skillId, authorId, "질문", "내용")
            val reply = Discussion.createReply(skillId, authorId, question.id, question.depth, "답변")
            assertEquals(1, reply.depth.toInt())

            every { discussionRepository.findById(reply.id) } returns reply
            every { discussionRepository.save(any()) } answers { firstArg() }
            every { skillInfoPort.getAuthorId(skillId) } returns skillAuthorId

            val result = service.createReply(skillId, reply.id.value, authorId, "대댓글 내용")

            assertEquals(2, result.depth)
        }

        @Test
        fun `should_not_throw_when_parentIsNotQuestion`() {
            // F43: isQuestion 가드가 제거되어 답변에도 대댓글 가능
            val parentReply =
                Discussion(
                    id = DiscussionId.generate(),
                    skillId = skillId,
                    authorId = authorId,
                    parentId = DiscussionId.generate(),
                    depth = 1,
                    title = null,
                    content = "답변",
                )
            every { discussionRepository.findById(parentReply.id) } returns parentReply
            every { discussionRepository.save(any()) } answers { firstArg() }
            every { skillInfoPort.getAuthorId(skillId) } returns skillAuthorId

            // 예외 없이 생성되어야 함
            val result = service.createReply(skillId, parentReply.id.value, authorId, "대댓글")
            assertEquals(2, result.depth)
        }
    }

    @Nested
    @DisplayName("답변 채택 해제 (F44)")
    inner class CancelAccept {
        @Test
        fun `should_cancelAccept_when_skillAuthorRequestsOnAcceptedReply`() {
            val reply = makeAcceptedReply()
            val savedSlot = slot<Discussion>()

            every { discussionRepository.findById(reply.id) } returns reply
            every { discussionRepository.save(capture(savedSlot)) } answers { savedSlot.captured }
            every { skillInfoPort.getAuthorId(skillId) } returns skillAuthorId

            service.cancelAccept(reply.id.value, skillAuthorId)

            assertFalse(savedSlot.captured.isAccepted)
        }

        @Test
        fun `should_throw_when_notSkillAuthor`() {
            val reply = makeAcceptedReply()
            val otherId = UUID.randomUUID()

            every { discussionRepository.findById(reply.id) } returns reply
            every { skillInfoPort.getAuthorId(skillId) } returns skillAuthorId

            val ex =
                assertThrows<BusinessException> {
                    service.cancelAccept(reply.id.value, otherId)
                }
            assertEquals(CommunityErrorCode.ONLY_SKILL_AUTHOR_CAN_ACCEPT.code, ex.errorCode.code)
        }

        @Test
        fun `should_throw_when_answerNotAccepted`() {
            val reply = Discussion.createReply(skillId, authorId, DiscussionId.generate(), 0, "채택 안 된 답변")
            assertFalse(reply.isAccepted)

            every { discussionRepository.findById(reply.id) } returns reply
            every { skillInfoPort.getAuthorId(skillId) } returns skillAuthorId

            val ex =
                assertThrows<BusinessException> {
                    service.cancelAccept(reply.id.value, skillAuthorId)
                }
            assertEquals(CommunityErrorCode.ANSWER_NOT_ACCEPTED.code, ex.errorCode.code)
        }

        @Test
        fun `should_throw_when_targetIsQuestion`() {
            val question = Discussion.createQuestion(skillId, authorId, "질문", "내용")

            every { discussionRepository.findById(question.id) } returns question

            val ex =
                assertThrows<BusinessException> {
                    service.cancelAccept(question.id.value, skillAuthorId)
                }
            assertEquals(CommunityErrorCode.DISCUSSION_NOT_FOUND.code, ex.errorCode.code)
        }

        @Test
        fun `should_allowReAccept_when_cancelAndAcceptAgain`() {
            val reply = makeAcceptedReply()
            val cancelledReply = reply.cancelAccept()

            // 채택 해제 후 다시 채택
            val reAcceptedSlot = slot<Discussion>()
            every { discussionRepository.findById(cancelledReply.id) } returns cancelledReply
            every { discussionRepository.save(capture(reAcceptedSlot)) } answers { reAcceptedSlot.captured }
            every { skillInfoPort.getAuthorId(skillId) } returns skillAuthorId

            service.acceptAnswer(cancelledReply.id.value, skillAuthorId)

            verify { discussionRepository.save(any()) }
            assertTrue(reAcceptedSlot.captured.isAccepted)
        }
    }

    private fun makeAcceptedReply(): Discussion =
        Discussion.createReply(skillId, authorId, DiscussionId.generate(), 0, "채택된 답변").acceptAnswer()
}
