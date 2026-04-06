package com.aicrafthub.notification.adapter.outbound.persistence

import com.aicrafthub.notification.application.port.outbound.EmailVerificationInfo
import com.aicrafthub.notification.application.port.outbound.UserEmailInfo
import com.aicrafthub.notification.application.port.outbound.UserInfoPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import java.time.Instant
import java.util.UUID

/**
 * 사용자 정보 조회 Adapter (Anti-Corruption Layer).
 * auth 모듈 도메인에 의존하지 않고, users 테이블을 직접 조회한다.
 */
@Component
class UserInfoAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : UserInfoPort {
    override fun getEmailAndNickname(userId: UUID): UserEmailInfo? =
        jdbcTemplate
            .query(
                "SELECT email, nickname FROM users WHERE id = ?",
                { rs, _ -> UserEmailInfo(rs.getString("email"), rs.getString("nickname")) },
                userId,
            ).firstOrNull()

    override fun isEmailVerified(userId: UUID): Boolean =
        jdbcTemplate
            .query(
                "SELECT email_verified FROM users WHERE id = ?",
                { rs, _ -> rs.getBoolean("email_verified") },
                userId,
            ).firstOrNull() ?: false

    override fun findByVerifyToken(token: String): EmailVerificationInfo? =
        jdbcTemplate
            .query(
                "SELECT id, email, email_verify_expires_at FROM users WHERE email_verify_token = ?",
                { rs, _ ->
                    EmailVerificationInfo(
                        userId = rs.getObject("id", UUID::class.java),
                        email = rs.getString("email"),
                        expiresAt = rs.getTimestamp("email_verify_expires_at")?.toInstant(),
                    )
                },
                token,
            ).firstOrNull()

    override fun setEmailVerified(userId: UUID) {
        jdbcTemplate.update(
            "UPDATE users SET email_verified = true, email_verify_token = NULL, email_verify_expires_at = NULL, updated_at = NOW() WHERE id = ?",
            userId,
        )
    }

    override fun setVerifyToken(
        userId: UUID,
        token: String,
        expiresAt: Instant,
    ) {
        jdbcTemplate.update(
            "UPDATE users SET email_verify_token = ?, email_verify_expires_at = ?, updated_at = NOW() WHERE id = ?",
            token,
            java.sql.Timestamp.from(expiresAt),
            userId,
        )
    }
}
