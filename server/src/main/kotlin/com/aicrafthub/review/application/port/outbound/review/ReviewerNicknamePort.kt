package com.aicrafthub.review.application.port.outbound.review

import java.util.UUID

/** 리뷰어 닉네임 조회 포트 (auth 모듈 도메인 참조 없이 users 테이블 직접 쿼리) */
interface ReviewerNicknamePort {
    fun getNickname(userId: UUID): String?

    fun getNicknames(userIds: List<UUID>): Map<UUID, String>
}
