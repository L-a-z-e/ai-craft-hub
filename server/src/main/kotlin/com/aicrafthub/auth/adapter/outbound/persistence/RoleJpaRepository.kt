package com.aicrafthub.auth.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface RoleJpaRepository : JpaRepository<RoleJpaEntity, Int> {
    fun findByName(name: String): RoleJpaEntity?

    fun findAllByNameIn(names: Set<String>): List<RoleJpaEntity>
}
