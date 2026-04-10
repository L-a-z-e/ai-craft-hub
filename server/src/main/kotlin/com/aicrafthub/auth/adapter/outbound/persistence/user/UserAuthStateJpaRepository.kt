package com.aicrafthub.auth.adapter.outbound.persistence.user

import org.springframework.data.jpa.repository.JpaRepository

/**
 * user_auth_state Repository.
 * PK = user_id(Long)이므로 findById(userId)로 조회한다.
 */
interface UserAuthStateJpaRepository : JpaRepository<UserAuthStateJpaEntity, Long>
