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
import java.time.Instant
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
            // 질문은 채택 대상이 아니므로 TARGET_IS_NOT_ANSWER(400)를 반환해야 한다 (Minor-3)
            assertEquals(CommunityErrorCode.TARGET_IS_NOT_ANSWER.code, ex.errorCode.code)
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

    @Nested
    @DisplayName("getDetail — 재귀 대댓글 조회 (F43 Major-2)")
    inner class GetDetailWithRecursiveReplies {
        @Test
        fun `should_return_all_depth_replies_when_recursive_tree_has_3_levels`() {
            // 질문 → 답변(depth=1) → 대댓글(depth=2) → 대대댓글(depth=3) 구조
            val question = Discussion.createQuestion(skillId, authorId, "질문", "내용")
            val reply1 =
                Discussion(
                    id = DiscussionId.generate(),
                    skillId = skillId,
                    authorId = authorId,
                    parentId = question.id,
                    depth = 1,
                    title = null,
                    content = "depth=1 답변",
                    createdAt = Instant.now(),
                    updatedAt = Instant.now(),
                )
            val reply2 =
                Discussion(
                    id = DiscussionId.generate(),
                    skillId = skillId,
                    authorId = authorId,
                    parentId = reply1.id,
                    depth = 2,
                    title = null,
                    content = "depth=2 대댓글",
                    createdAt = Instant.now(),
                    updatedAt = Instant.now(),
                )
            val reply3 =
                Discussion(
                    id = DiscussionId.generate(),
                    skillId = skillId,
                    authorId = authorId,
                    parentId = reply2.id,
                    depth = 3,
                    title = null,
                    content = "depth=3 대대댓글",
                    createdAt = Instant.now(),
                    updatedAt = Instant.now(),
                )

            every { discussionRepository.findById(question.id) } returns question
            // WITH RECURSIVE CTE 조회: depth 1/2/3 전체 반환
            every { discussionRepository.findRepliesTreeByQuestionId(question.id) } returns
                listOf(reply1, reply2, reply3)
            every { userInfoPort.getNicknames(any()) } returns emptyMap()

            val result = service.getDetail(skillId, question.id.value)

            // replies에 depth 1, 2, 3 모두 포함되어야 한다
            assertEquals(3, result.replies?.size, "depth 1/2/3 대댓글 3건 모두 반환되어야 한다")
            val depths = result.replies?.map { it.depth } ?: emptyList()
            assertTrue(depths.containsAll(listOf(1, 2, 3)), "depth 1, 2, 3이 모두 포함되어야 한다")
        }

        @Test
        fun `should_return_empty_replies_when_no_replies`() {
            val question = Discussion.createQuestion(skillId, authorId, "질문", "내용")

            every { discussionRepository.findById(question.id) } returns question
            every { discussionRepository.findRepliesTreeByQuestionId(question.id) } returns emptyList()
            every { userInfoPort.getNicknames(any()) } returns emptyMap()

            val result = service.getDetail(skillId, question.id.value)

            assertTrue(result.replies.isNullOrEmpty(), "답변이 없으면 replies가 비어있어야 한다")
        }
    }

    @Nested
    @DisplayName("acceptAnswer — 에러 코드 (F44 Minor-3)")
    inner class AcceptAnswerErrorCode {
        @Test
        fun `should_throw_TARGET_IS_NOT_ANSWER_when_acceptAnswer_on_question`() {
            val question = Discussion.createQuestion(skillId, authorId, "질문", "내용")

            every { discussionRepository.findById(question.id) } returns question

            val ex =
                assertThrows<BusinessException> {
                    service.acceptAnswer(question.id.value, skillAuthorId)
                }
            // 질문에 acceptAnswer 호출 시 TARGET_IS_NOT_ANSWER(400)를 반환해야 한다 (Minor-3)
            assertEquals(CommunityErrorCode.TARGET_IS_NOT_ANSWER.code, ex.errorCode.code)
        }
    }

    @Nested
    @DisplayName("질문 작성 — PUBLISHED 상태 가드")
    inner class CreateQuestion {
        @Test
        fun `should_throw_when_createOnNonPublishedSkill`() {
            // DRAFT/ARCHIVED 상태의 스킬에 질문 작성 시도 → SKILL_NOT_PUBLISHED(404)
            every { skillInfoPort.existsPublished(skillId) } returns false

            val ex =
                assertThrows<BusinessException> {
                    service.createQuestion(skillId, authorId, "질문 제목", "질문 내용")
                }
            assertEquals(CommunityErrorCode.SKILL_NOT_PUBLISHED.code, ex.errorCode.code)
        }
    }

    @Nested
    @DisplayName("acceptAnswer — 정상 채택")
    inner class AcceptAnswer {
        @Test
        fun `should_acceptAnswer_when_skillOwner`() {
            val reply = Discussion.createReply(skillId, authorId, DiscussionId.generate(), 0, "채택 대상 답변")
            val savedSlot = slot<Discussion>()

            every { discussionRepository.findById(reply.id) } returns reply
            every { skillInfoPort.getAuthorId(skillId) } returns skillAuthorId
            every { discussionRepository.save(capture(savedSlot)) } answers { savedSlot.captured }

            service.acceptAnswer(reply.id.value, skillAuthorId)

            assertTrue(savedSlot.captured.isAccepted)
        }

        @Test
        fun `should_throw_when_acceptByNonOwner`() {
            val reply = Discussion.createReply(skillId, authorId, DiscussionId.generate(), 0, "채택 대상 답변")
            val otherId = UUID.randomUUID()

            every { discussionRepository.findById(reply.id) } returns reply
            every { skillInfoPort.getAuthorId(skillId) } returns skillAuthorId

            val ex =
                assertThrows<BusinessException> {
                    service.acceptAnswer(reply.id.value, otherId)
                }
            assertEquals(CommunityErrorCode.ONLY_SKILL_AUTHOR_CAN_ACCEPT.code, ex.errorCode.code)
        }
    }

    private fun makeAcceptedReply(): Discussion =
        Discussion.createReply(skillId, authorId, DiscussionId.generate(), 0, "채택된 답변").acceptAnswer()
}
