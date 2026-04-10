package com.aicrafthub.auth.domain.model.session

/**
 * Refresh Token 생애주기 액션. 감사 로그에 기록된다.
 */
enum class TokenAction {
    ISSUED,
    USED,
    REVOKED,
    THEFT_DETECTED,
}
