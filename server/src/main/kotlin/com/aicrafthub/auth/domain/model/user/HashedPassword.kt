package com.aicrafthub.auth.domain.model.user

/**
 * 해시된 비밀번호. 불투명 래퍼로 해시 알고리즘을 도메인이 알지 못한다.
 */
@JvmInline
value class HashedPassword(
    val value: String,
)
