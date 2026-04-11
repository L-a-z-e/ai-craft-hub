package com.aicrafthub.community.adapter.outbound.persistence.discussion

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface DiscussionJpaRepository : JpaRepository<DiscussionJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): DiscussionJpaEntity?

    fun findByPublicIdAndDeletedAtIsNull(publicId: UUID): DiscussionJpaEntity?
}
