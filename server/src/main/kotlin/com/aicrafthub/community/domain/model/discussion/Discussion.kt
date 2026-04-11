package com.aicrafthub.community.domain.model.discussion

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/** 스킬별 Q&A 디스커션. parent_id가 null이면 질문, non-null이면 답변 */
class Discussion(
    id: DiscussionId,
    val internalId: Long = 0L,
    val skillId: UUID,
    val authorId: UUID,
    val parentId: DiscussionId?,
    val depth: Short = 0,
    val title: String?,
    val content: String,
    val isAccepted: Boolean = false,
    val deletedAt: Instant? = null,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<DiscussionId>(id, createdAt, updatedAt) {
    val isQuestion: Boolean get() = parentId == null

    val isDeleted: Boolean get() = deletedAt != null

    fun acceptAnswer(): Discussion =
        Discussion(
            id = id,
            internalId = internalId,
            skillId = skillId,
            authorId = authorId,
            parentId = parentId,
            depth = depth,
            title = title,
            content = content,
            isAccepted = true,
            deletedAt = deletedAt,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun cancelAccept(): Discussion =
        Discussion(
            id = id,
            internalId = internalId,
            skillId = skillId,
            authorId = authorId,
            parentId = parentId,
            depth = depth,
            title = title,
            content = content,
            isAccepted = false,
            deletedAt = deletedAt,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun updateContent(newContent: String): Discussion =
        Discussion(
            id = id,
            internalId = internalId,
            skillId = skillId,
            authorId = authorId,
            parentId = parentId,
            depth = depth,
            title = title,
            content = newContent,
            isAccepted = isAccepted,
            deletedAt = deletedAt,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun softDelete(): Discussion =
        Discussion(
            id = id,
            internalId = internalId,
            skillId = skillId,
            authorId = authorId,
            parentId = parentId,
            depth = depth,
            title = title,
            content = content,
            isAccepted = isAccepted,
            deletedAt = Instant.now(),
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
                depth = 0,
                title = title,
                content = content,
            )

        fun createReply(
            skillId: UUID,
            authorId: UUID,
            parentId: DiscussionId,
            parentDepth: Short,
            content: String,
        ): Discussion =
            Discussion(
                id = DiscussionId.generate(),
                skillId = skillId,
                authorId = authorId,
                parentId = parentId,
                depth = (parentDepth + 1).toShort(),
                title = null,
                content = content,
            )
    }
}
