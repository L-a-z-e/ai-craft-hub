package com.aicrafthub.lab.domain.model.harness

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/** 스킬 조합 체계. 여러 스킬을 하나의 워크플로우로 구성한다. */
class Harness(
    id: HarnessId,
    val internalId: Long = 0L,
    val creatorId: UUID,
    val name: String,
    val description: String?,
    val isPublic: Boolean = false,
    val status: HarnessStatus = HarnessStatus.DRAFT,
    val skills: List<HarnessSkillBinding> = emptyList(),
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<HarnessId>(id, createdAt, updatedAt) {
    fun update(
        name: String,
        description: String?,
    ): Harness =
        Harness(
            id = id,
            internalId = internalId,
            creatorId = creatorId,
            name = name,
            description = description,
            isPublic = isPublic,
            status = status,
            skills = skills,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun addSkill(binding: HarnessSkillBinding): Harness =
        Harness(
            id = id,
            internalId = internalId,
            creatorId = creatorId,
            name = name,
            description = description,
            isPublic = isPublic,
            status = status,
            skills = skills + binding,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun removeSkill(skillId: UUID): Harness =
        Harness(
            id = id,
            internalId = internalId,
            creatorId = creatorId,
            name = name,
            description = description,
            isPublic = isPublic,
            status = status,
            skills = skills.filter { it.skillId != skillId },
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun publish(): Harness =
        Harness(
            id = id,
            internalId = internalId,
            creatorId = creatorId,
            name = name,
            description = description,
            isPublic = true,
            status = HarnessStatus.PUBLISHED,
            skills = skills,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun archive(): Harness {
        check(status == HarnessStatus.PUBLISHED) {
            "PUBLISHED 상태에서만 ARCHIVED로 전이할 수 있습니다. 현재 상태: $status"
        }
        return Harness(
            id = id,
            internalId = internalId,
            creatorId = creatorId,
            name = name,
            description = description,
            isPublic = false,
            status = HarnessStatus.ARCHIVED,
            skills = skills,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )
    }

    companion object {
        private const val MAX_SKILLS = 10

        fun create(
            creatorId: UUID,
            name: String,
            description: String?,
        ): Harness =
            Harness(
                id = HarnessId.generate(),
                creatorId = creatorId,
                name = name,
                description = description,
            )

        fun maxSkills(): Int = MAX_SKILLS
    }
}
