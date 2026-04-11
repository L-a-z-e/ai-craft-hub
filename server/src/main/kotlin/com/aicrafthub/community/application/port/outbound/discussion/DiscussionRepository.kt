package com.aicrafthub.community.application.port.outbound.discussion

import com.aicrafthub.community.domain.model.discussion.Discussion
import com.aicrafthub.community.domain.model.discussion.DiscussionId
import java.util.UUID

/** 디스커션 저장소 Output Port */
interface DiscussionRepository {
    fun save(discussion: Discussion): Discussion

    fun findById(id: DiscussionId): Discussion?

    fun delete(id: DiscussionId)

    /** 특정 스킬의 root 질문 목록 (parent_id IS NULL), replyCount 포함 */
    fun findQuestionsBySkillId(
        skillId: UUID,
        page: Int,
        size: Int,
    ): List<DiscussionWithReplyCount>

    fun countQuestionsBySkillId(skillId: UUID): Long

    /** 특정 질문의 답변 목록 */
    fun findRepliesByParentId(parentId: DiscussionId): List<Discussion>
}

/** 디스커션 + 답변 수 */
data class DiscussionWithReplyCount(
    val discussion: Discussion,
    val replyCount: Int,
)
