package com.aicrafthub.community.domain.model

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/** 스킬별 Q&A 디스커션. parent_id가 null이면 질문, non-null이면 답변 */
class Discussion(
    id: DiscussionId,
    val skillId: UUID,
    val authorId: UUID,
    val parentId: DiscussionId?,
    val title: String?,
    val content: String,
    val isAccepted: Boolean = false,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<DiscussionId>(id, createdAt, updatedAt) {
    val isQuestion: Boolean get() = parentId == null

    fun acceptAnswer(): Discussion =
        Discussion(
            id = id,
            skillId = skillId,
            authorId = authorId,
            parentId = parentId,
            title = title,
            content = content,
            isAccepted = true,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun updateContent(newContent: String): Discussion =
        Discussion(
            id = id,
            skillId = skillId,
            authorId = authorId,
            parentId = parentId,
            title = title,
            content = newContent,
            isAccepted = isAccepted,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        fun createQuestion(
            skillId: UUID,
            authorId: UUID,
            title: String,
            content: String,
        ): Discussion =
            Discussion(
                id = DiscussionId.generate(),
                skillId = skillId,
                authorId = authorId,
                parentId = null,
                title = title,
                content = content,
            )

        fun createReply(
            skillId: UUID,
            authorId: UUID,
            parentId: DiscussionId,
            content: String,
        ): Discussion =
            Discussion(
                id = DiscussionId.generate(),
                skillId = skillId,
                authorId = authorId,
                parentId = parentId,
                title = null,
                content = content,
            )
    }
}
