package com.aicrafthub.community.application.dto.shared

import com.aicrafthub.community.domain.model.discussion.Discussion
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "디스커션 요약 (질문 목록용)")
data class DiscussionSummaryResult(
    val id: UUID,
    val skillId: UUID,
    val authorId: UUID,
    val authorNickname: String?,
    val title: String?,
    val content: String,
    val isAccepted: Boolean,
    val replyCount: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
)

@Schema(description = "디스커션 상세 (질문 + 답변)")
data class DiscussionDetailResult(
    val id: UUID,
    val skillId: UUID,
    val authorId: UUID,
    val authorNickname: String?,
    val parentId: UUID?,
    val depth: Int,
    val title: String?,
    val content: String,
    val isAccepted: Boolean,
    val replies: List<DiscussionDetailResult>?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(
            discussion: Discussion,
            authorNickname: String?,
            replies: List<DiscussionDetailResult>? = null,
        ): DiscussionDetailResult =
            DiscussionDetailResult(
                id = discussion.id.value,
                skillId = discussion.skillId,
                authorId = discussion.authorId,
                authorNickname = authorNickname,
                parentId = discussion.parentId?.value,
                depth = discussion.depth.toInt(),
                title = discussion.title,
                content = discussion.content,
                isAccepted = discussion.isAccepted,
                replies = replies,
                createdAt = discussion.createdAt,
                updatedAt = discussion.updatedAt,
            )
    }
}
