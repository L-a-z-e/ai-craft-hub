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
 * auth 모듈 도메인에 의존하지 않고 users/user_profiles/user_auth_state/email_verifications 테이블을 직접 조회한다.
 */
@Component
class UserInfoAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : UserInfoPort {
    override fun getEmailAndNickname(userId: UUID): UserEmailInfo? =
        jdbcTemplate
            .query(
                """
                SELECT u.email, up.nickname
                FROM users u
                JOIN user_profiles up ON up.user_id = u.id
                WHERE u.public_id = ?
                """.trimIndent(),
                { rs, _ -> UserEmailInfo(rs.getString("email"), rs.getString("nickname")) },
                userId,
            ).firstOrNull()

    override fun isEmailVerified(userId: UUID): Boolean =
        jdbcTemplate
            .query(
                """
                SELECT uas.email_verified
                FROM user_auth_state uas
                JOIN users u ON u.id = uas.user_id
                WHERE u.public_id = ?
                """.trimIndent(),
                { rs, _ -> rs.getBoolean("email_verified") },
                userId,
            ).firstOrNull() ?: false

    override fun findByVerifyToken(token: String): EmailVerificationInfo? =
        jdbcTemplate
            .query(
                """
                SELECT u.public_id, u.email, ev.expires_at
                FROM email_verifications ev
                JOIN users u ON u.id = ev.user_id
                WHERE ev.token = ?
                """.trimIndent(),
                { rs, _ ->
                    EmailVerificationInfo(
                        userId = rs.getObject("public_id", UUID::class.java),
                        email = rs.getString("email"),
                        expiresAt = rs.getTimestamp("expires_at")?.toInstant(),
                    )
                },
                token,
            ).firstOrNull()

    override fun setEmailVerified(userId: UUID) {
        jdbcTemplate.update(
            """
            UPDATE user_auth_state
            SET email_verified = true, updated_at = NOW()
            WHERE user_id = (SELECT id FROM users WHERE public_id = ?)
            """.trimIndent(),
            userId,
        )
    }

    override fun setVerifyToken(
        userId: UUID,
        token: String,
        expiresAt: Instant,
    ) {
        // 기존 레코드가 있으면 삭제 후 새로 INSERT (upsert)
        jdbcTemplate.update(
            "DELETE FROM email_verifications WHERE user_id = (SELECT id FROM users WHERE public_id = ?)",
            userId,
        )
        jdbcTemplate.update(
            """
            INSERT INTO email_verifications (user_id, token, expires_at, created_at)
            VALUES ((SELECT id FROM users WHERE public_id = ?), ?, ?, NOW())
            """.trimIndent(),
            userId,
            token,
            java.sql.Timestamp.from(expiresAt),
        )
    }
}
