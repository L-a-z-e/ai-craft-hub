package com.aicrafthub.community.adapter.outbound.persistence.discussion

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "discussions")
class DiscussionJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "skill_id", nullable = false)
    val skillId: Long,
    @Column(name = "author_id", nullable = false)
    val authorId: Long,
    @Column(name = "parent_id")
    val parentId: Long? = null,
    @Column(nullable = false)
    val depth: Short = 0,
    @Column(length = 200)
    val title: String? = null,
    @Column(nullable = false, length = 5000)
    val content: String,
    @Column(name = "is_accepted", nullable = false)
    val isAccepted: Boolean = false,
    @Column(name = "deleted_at")
    val deletedAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
