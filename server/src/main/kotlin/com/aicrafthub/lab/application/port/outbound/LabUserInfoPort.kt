package com.aicrafthub.lab.application.port.outbound

import java.util.UUID

/** 사용자 정보 ACL Port (users 테이블 직접 조회) */
interface LabUserInfoPort {
    fun existsById(userId: UUID): Boolean

    fun getNickname(userId: UUID): String?

    fun getNicknames(userIds: Set<UUID>): Map<UUID, String?>
}
