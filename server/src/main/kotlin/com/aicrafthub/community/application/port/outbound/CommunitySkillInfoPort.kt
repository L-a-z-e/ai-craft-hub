package com.aicrafthub.community.application.port.outbound

import java.util.UUID

/** 스킬 정보 조회 ACL Port (skills 테이블) */
interface CommunitySkillInfoPort {
    fun getAuthorId(skillId: UUID): UUID?

    fun existsPublished(skillId: UUID): Boolean

    /** 팔로우 피드: 팔로우한 창작자의 PUBLISHED 스킬 조회 (서브쿼리 방식) */
    fun findFeedSkills(
        userId: UUID,
        page: Int,
        size: Int,
    ): FeedResult
}

data class FeedSkillInfo(
    val id: UUID,
    val title: String,
    val description: String,
    val authorId: UUID,
    val authorNickname: String?,
    val categoryName: String?,
    val tags: List<String>,
    val avgRating: Double,
    val reviewCount: Int,
    val downloadCount: Int,
    val thumbnailUrl: String?,
    val createdAt: java.time.Instant,
)

data class FeedResult(
    val items: List<FeedSkillInfo>,
    val totalElements: Long,
)
