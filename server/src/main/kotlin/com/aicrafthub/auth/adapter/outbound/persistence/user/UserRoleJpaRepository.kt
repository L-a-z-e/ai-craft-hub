package com.aicrafthub.auth.adapter.outbound.persistence.user

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query

interface UserRoleJpaRepository : JpaRepository<UserRoleJpaEntity, UserRoleId> {
    fun findByIdUserId(userId: Long): List<UserRoleJpaEntity>

    @Modifying
    @Query("DELETE FROM UserRoleJpaEntity ur WHERE ur.id.userId = :userId")
    fun deleteByUserId(userId: Long)
}
