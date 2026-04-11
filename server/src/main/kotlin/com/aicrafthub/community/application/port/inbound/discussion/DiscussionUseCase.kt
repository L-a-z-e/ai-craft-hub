package com.aicrafthub.community.application.port.inbound.discussion

import com.aicrafthub.community.application.dto.shared.DiscussionDetailResult
import com.aicrafthub.community.application.dto.shared.DiscussionSummaryResult
import java.util.UUID

/** 디스커션 Input Port */
interface DiscussionUseCase {
    fun createQuestion(
        skillId: UUID,
        authorId: UUID,
        title: String,
        content: String,
    ): DiscussionDetailResult

    fun createReply(
        skillId: UUID,
        parentId: UUID,
        authorId: UUID,
        content: String,
    ): DiscussionDetailResult

    fun getQuestions(
        skillId: UUID,
        page: Int,
        size: Int,
    ): DiscussionListResult

    fun getDetail(
        skillId: UUID,
        discussionId: UUID,
    ): DiscussionDetailResult

    fun update(
        discussionId: UUID,
        authorId: UUID,
        content: String,
    ): DiscussionDetailResult

    fun delete(
        discussionId: UUID,
        authorId: UUID,
    )

    fun acceptAnswer(
        discussionId: UUID,
        currentUserId: UUID,
    )

    fun cancelAccept(
        discussionId: UUID,
        currentUserId: UUID,
    )
}

data class DiscussionListResult(
    val items: List<DiscussionSummaryResult>,
    val totalElements: Long,
    val totalPages: Int,
)
