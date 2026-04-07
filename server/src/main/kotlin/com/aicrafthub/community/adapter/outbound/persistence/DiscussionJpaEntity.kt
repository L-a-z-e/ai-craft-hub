package com.aicrafthub.community.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "discussions")
class DiscussionJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(name = "author_id", nullable = false)
    val authorId: UUID,
    @Column(name = "parent_id")
    val parentId: UUID? = null,
    @Column(length = 200)
    val title: String? = null,
    @Column(nullable = false, columnDefinition = "TEXT")
    val content: String,
    @Column(name = "is_accepted", nullable = false)
    val isAccepted: Boolean = false,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
