package com.aicrafthub.auth.domain.model

/**
 * 사용자 역할. 스킬을 게시하면 CREATOR로 전환된다.
 */
enum class UserRole {
    USER,
    CREATOR,
    ADMIN,
}
