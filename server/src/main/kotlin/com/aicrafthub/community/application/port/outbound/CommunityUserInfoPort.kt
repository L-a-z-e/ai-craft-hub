package com.aicrafthub.community.application.port.outbound

import java.util.UUID

/** 사용자 정보 조회 ACL Port (users 테이블) */
interface CommunityUserInfoPort {
    fun existsById(userId: UUID): Boolean

    fun getNickname(userId: UUID): String?

    /** 일괄 닉네임 조회 (N+1 방지) */
    fun getNicknames(userIds: Set<UUID>): Map<UUID, String?>
}
