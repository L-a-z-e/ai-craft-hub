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

    /** 특정 질문의 답변 목록 (depth 1, 단일 레벨) */
    fun findRepliesByParentId(parentId: DiscussionId): List<Discussion>

    /**
     * 특정 질문 하위의 전체 대댓글 트리를 WITH RECURSIVE CTE로 한 번에 조회.
     * - depth 상한 5: 시각적 한계 및 무한 재귀 성능 위험 회피
     * - 삭제된 항목(deleted_at IS NOT NULL) 제외
     * - depth ASC, created_at ASC 순서로 반환
     */
    fun findRepliesTreeByQuestionId(questionId: DiscussionId): List<Discussion>
}

/** 디스커션 + 답변 수 */
data class DiscussionWithReplyCount(
    val discussion: Discussion,
    val replyCount: Int,
)
