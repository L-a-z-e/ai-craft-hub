package com.aicrafthub.auth.adapter.outbound.persistence.user

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.Table
import java.io.Serializable
import java.time.Instant

@Embeddable
data class UserRoleId(
    @Column(name = "user_id")
    val userId: Long = 0L,
    @Column(name = "role_id")
    val roleId: Int = 0,
) : Serializable

@Entity
@Table(name = "user_roles")
class UserRoleJpaEntity(
    @EmbeddedId
    val id: UserRoleId,
    @Column(name = "assigned_at", nullable = false, updatable = false)
    val assignedAt: Instant = Instant.now(),
)
