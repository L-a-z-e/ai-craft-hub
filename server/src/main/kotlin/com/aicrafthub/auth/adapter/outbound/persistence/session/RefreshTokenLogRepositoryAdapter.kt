package com.aicrafthub.auth.adapter.outbound.persistence.session

import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenLogEntry
import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenLogRepository
import com.aicrafthub.auth.domain.model.session.TokenAction
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class RefreshTokenLogRepositoryAdapter(
    private val jpaRepository: RefreshTokenLogJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
) : RefreshTokenLogRepository {
    override fun log(entry: RefreshTokenLogEntry) {
        val userInternalId = resolveUserInternalId(entry)
        jpaRepository.save(
            RefreshTokenLogJpaEntity(
                userId = userInternalId,
                tokenJti = entry.tokenJti,
                familyId = entry.familyId,
                action = entry.action.name,
                ipAddress = entry.ipAddress,
                userAgent = entry.userAgent,
            ),
        )
    }

    override fun existsByJtiAndAction(
        jti: String,
        action: TokenAction,
    ): Boolean = jpaRepository.existsByTokenJtiAndAction(jti, action.name)

    /** publicId(UUID)로 users.id(Long)를 조회한다. 존재하지 않으면 0L을 반환한다. */
    private fun resolveUserInternalId(entry: RefreshTokenLogEntry): Long =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                entry.userId.value,
            ).firstOrNull() ?: 0L
}
