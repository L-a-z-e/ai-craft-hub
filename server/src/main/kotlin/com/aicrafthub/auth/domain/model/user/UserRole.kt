package com.aicrafthub.auth.domain.model.user

/**
 * 사용자 역할. DB의 roles 테이블과 동기화된다.
 */
enum class UserRole {
    USER,
    CREATOR,
    MODERATOR,
    ADMIN,
}
