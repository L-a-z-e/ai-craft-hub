package com.aicrafthub.community.application.service.discussion

import com.aicrafthub.common.domain.event.DiscussionCreatedEvent
import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.community.application.dto.shared.DiscussionDetailResult
import com.aicrafthub.community.application.dto.shared.DiscussionSummaryResult
import com.aicrafthub.community.application.port.inbound.discussion.DiscussionListResult
import com.aicrafthub.community.application.port.inbound.discussion.DiscussionUseCase
import com.aicrafthub.community.application.port.outbound.CommunitySkillInfoPort
import com.aicrafthub.community.application.port.outbound.CommunityUserInfoPort
import com.aicrafthub.community.application.port.outbound.discussion.DiscussionRepository
import com.aicrafthub.community.domain.model.discussion.Discussion
import com.aicrafthub.community.domain.model.discussion.DiscussionId
import com.aicrafthub.community.domain.model.shared.CommunityErrorCode
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class DiscussionService(
    private val discussionRepository: DiscussionRepository,
    private val skillInfoPort: CommunitySkillInfoPort,
    private val userInfoPort: CommunityUserInfoPort,
    private val eventPublisher: ApplicationEventPublisher,
) : DiscussionUseCase {
    override fun createQuestion(
        skillId: UUID,
        authorId: UUID,
        title: String,
        content: String,
    ): DiscussionDetailResult {
        if (!skillInfoPort.existsPublished(skillId)) {
            throw BusinessException(CommunityErrorCode.SKILL_NOT_PUBLISHED)
        }

        val discussion = Discussion.createQuestion(skillId, authorId, title, content)
        val saved = discussionRepository.save(discussion)

        publishEvent(saved)

        val nickname = userInfoPort.getNickname(authorId)
        return DiscussionDetailResult.from(saved, nickname)
    }

    override fun createReply(
        skillId: UUID,
        parentId: UUID,
        authorId: UUID,
        content: String,
    ): DiscussionDetailResult {
        val parent =
            discussionRepository.findById(DiscussionId(parentId))
                ?: throw BusinessException(CommunityErrorCode.DISCUSSION_NOT_FOUND)

        val reply = Discussion.createReply(skillId, authorId, DiscussionId(parentId), parent.depth, content)
        val saved = discussionRepository.save(reply)

        publishEvent(saved)

        val nickname = userInfoPort.getNickname(authorId)
        return DiscussionDetailResult.from(saved, nickname)
    }

    @Transactional(readOnly = true)
    override fun getQuestions(
        skillId: UUID,
        page: Int,
        size: Int,
    ): DiscussionListResult {
        val total = discussionRepository.countQuestionsBySkillId(skillId)
        val totalPages = if (size > 0) ((total + size - 1) / size).toInt() else 0
        if (total == 0L) return DiscussionListResult(emptyList(), 0, 0)

        val questions = discussionRepository.findQuestionsBySkillId(skillId, page, size)
        val authorIds = questions.map { it.discussion.authorId }.toSet()
        val nicknames = userInfoPort.getNicknames(authorIds)

        val items =
            questions.map {
                DiscussionSummaryResult(
                    id = it.discussion.id.value,
                    skillId = it.discussion.skillId,
                    authorId = it.discussion.authorId,
                    authorNickname = nicknames[it.discussion.authorId],
                    title = it.discussion.title,
                    content = it.discussion.content,
                    isAccepted = it.discussion.isAccepted,
                    replyCount = it.replyCount,
                    createdAt = it.discussion.createdAt,
                    updatedAt = it.discussion.updatedAt,
                )
            }
        return DiscussionListResult(items, total, totalPages)
    }

    @Transactional(readOnly = true)
    override fun getDetail(
        skillId: UUID,
        discussionId: UUID,
    ): DiscussionDetailResult {
        val discussion =
            discussionRepository.findById(DiscussionId(discussionId))
                ?: throw BusinessException(CommunityErrorCode.DISCUSSION_NOT_FOUND)

        // WITH RECURSIVE CTE로 depth 1~5의 전체 대댓글 트리를 한 번에 조회
        val replyList = discussionRepository.findRepliesTreeByQuestionId(discussion.id)
        val allAuthorIds = (replyList.map { it.authorId } + discussion.authorId).toSet()
        val nicknames = userInfoPort.getNicknames(allAuthorIds)

        val replies =
            replyList.map { reply ->
                DiscussionDetailResult.from(reply, nicknames[reply.authorId])
            }

        return DiscussionDetailResult.from(discussion, nicknames[discussion.authorId], replies)
    }

    override fun update(
        discussionId: UUID,
        authorId: UUID,
        content: String,
    ): DiscussionDetailResult {
        val discussion =
            discussionRepository.findById(DiscussionId(discussionId))
                ?: throw BusinessException(CommunityErrorCode.DISCUSSION_NOT_FOUND)

        if (discussion.authorId != authorId) {
            throw BusinessException(CommunityErrorCode.DISCUSSION_PERMISSION_DENIED)
        }

        val updated = discussion.updateContent(content)
        val saved = discussionRepository.save(updated)

        val nickname = userInfoPort.getNickname(authorId)
        return DiscussionDetailResult.from(saved, nickname)
    }

    override fun delete(
        discussionId: UUID,
        authorId: UUID,
    ) {
        val discussion =
            discussionRepository.findById(DiscussionId(discussionId))
                ?: throw BusinessException(CommunityErrorCode.DISCUSSION_NOT_FOUND)

        if (discussion.isDeleted) {
            throw BusinessException(CommunityErrorCode.DISCUSSION_NOT_FOUND)
        }

        if (discussion.authorId != authorId) {
            throw BusinessException(CommunityErrorCode.DISCUSSION_PERMISSION_DENIED)
        }

        discussionRepository.save(discussion.softDelete())
    }

    override fun acceptAnswer(
        discussionId: UUID,
        currentUserId: UUID,
    ) {
        val discussion =
            discussionRepository.findById(DiscussionId(discussionId))
                ?: throw BusinessException(CommunityErrorCode.DISCUSSION_NOT_FOUND)

        if (discussion.isQuestion) {
            throw BusinessException(CommunityErrorCode.TARGET_IS_NOT_ANSWER)
        }
        if (discussion.isAccepted) {
            throw BusinessException(CommunityErrorCode.ANSWER_ALREADY_ACCEPTED)
        }

        val skillAuthorId = skillInfoPort.getAuthorId(discussion.skillId)
        if (skillAuthorId != currentUserId) {
            throw BusinessException(CommunityErrorCode.ONLY_SKILL_AUTHOR_CAN_ACCEPT)
        }

        val accepted = discussion.acceptAnswer()
        discussionRepository.save(accepted)
    }

    override fun cancelAccept(
        discussionId: UUID,
        currentUserId: UUID,
    ) {
        val discussion =
            discussionRepository.findById(DiscussionId(discussionId))
                ?: throw BusinessException(CommunityErrorCode.DISCUSSION_NOT_FOUND)

        if (discussion.isQuestion) {
            throw BusinessException(CommunityErrorCode.TARGET_IS_NOT_ANSWER)
        }
        if (!discussion.isAccepted) {
            throw BusinessException(CommunityErrorCode.ANSWER_NOT_ACCEPTED)
        }

        val skillAuthorId = skillInfoPort.getAuthorId(discussion.skillId)
        if (skillAuthorId != currentUserId) {
            throw BusinessException(CommunityErrorCode.ONLY_SKILL_AUTHOR_CAN_ACCEPT)
        }

        val cancelled = discussion.cancelAccept()
        discussionRepository.save(cancelled)
    }

    private fun publishEvent(discussion: Discussion) {
        val skillAuthorId = skillInfoPort.getAuthorId(discussion.skillId) ?: return
        val authorNickname = userInfoPort.getNickname(discussion.authorId) ?: "사용자"

        eventPublisher.publishEvent(
            DiscussionCreatedEvent(
                discussionId = discussion.id.value,
                skillId = discussion.skillId,
                skillAuthorId = skillAuthorId,
                authorId = discussion.authorId,
                authorNickname = authorNickname,
                isReply = !discussion.isQuestion,
            ),
        )
    }
}
