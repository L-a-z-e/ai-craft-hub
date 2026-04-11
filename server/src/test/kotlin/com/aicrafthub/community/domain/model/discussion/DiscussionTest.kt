package com.aicrafthub.community.domain.model.discussion

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID

@DisplayName("Discussion 도메인 모델")
class DiscussionTest {
    private val skillId = UUID.randomUUID()
    private val authorId = UUID.randomUUID()

    @Nested
    @DisplayName("대댓글 무한 중첩 (F43)")
    inner class NestedReplies {
        @Test
        fun `should_createQuestion_when_parentIsNull`() {
            val question = Discussion.createQuestion(skillId, authorId, "제목", "내용")

            assertTrue(question.isQuestion)
            assertNull(question.parentId)
            assertEquals(0, question.depth)
        }

        @Test
        fun `should_createReply_with_depth1_when_parentIsQuestion`() {
            val question = Discussion.createQuestion(skillId, authorId, "제목", "내용")
            val reply = Discussion.createReply(skillId, authorId, question.id, question.depth, "답변 내용")

            assertFalse(reply.isQuestion)
            assertEquals(question.id, reply.parentId)
            assertEquals(1, reply.depth)
        }

        @Test
        fun `should_createNestedReply_with_depth2_when_parentIsReply`() {
            // 질문 → 답변 → 대댓글 (3단계)
            val question = Discussion.createQuestion(skillId, authorId, "제목", "내용")
            val reply = Discussion.createReply(skillId, authorId, question.id, question.depth, "답변")
            val nestedReply = Discussion.createReply(skillId, authorId, reply.id, reply.depth, "대댓글")

            assertEquals(2, nestedReply.depth.toInt())
            assertEquals(reply.id, nestedReply.parentId)
        }

        @Test
        fun `should_createDeeplyNestedReply_when_parentHasArbitraryDepth`() {
            // depth 4 댓글에 대한 답글 → depth 5
            val deepParent =
                Discussion(
                    id = DiscussionId.generate(),
                    skillId = skillId,
                    authorId = authorId,
                    parentId = DiscussionId.generate(),
                    depth = 4,
                    title = null,
                    content = "깊은 댓글",
                )

            val deeperReply = Discussion.createReply(skillId, authorId, deepParent.id, deepParent.depth, "더 깊은 댓글")

            assertEquals(5, deeperReply.depth.toInt())
        }
    }
}
