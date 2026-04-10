package com.aicrafthub.auth.adapter.outbound.persistence.user

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Transient
import org.springframework.data.domain.Persistable
import java.time.Instant

/**
 * user_auth_state 테이블 JPA Entity.
 * PK = user_id (BIGINT), @GeneratedValue 없음 — 1:1 관계.
 *
 * 수동 PK 엔티티는 Spring Data JPA가 isNew()=false로 판단해 항상 merge를 호출한다.
 * Persistable<Long>을 구현해 신규/기존 여부를 명시적으로 제어한다.
 */
@Entity
@Table(name = "user_auth_state")
class UserAuthStateJpaEntity(
    @Id
    @Column(name = "user_id")
    val userId: Long,
    @Column(name = "login_fail_count", nullable = false)
    val loginFailCount: Short = 0,
    @Column(name = "locked_until")
    val lockedUntil: Instant? = null,
    @Column(name = "email_verified", nullable = false)
    val emailVerified: Boolean = false,
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
    /** 신규 생성 시 true — save() 후 false로 전환됨 */
    @Transient
    private val isNew: Boolean = false,
) : Persistable<Long> {
    override fun getId(): Long = userId

    override fun isNew(): Boolean = isNew
}
