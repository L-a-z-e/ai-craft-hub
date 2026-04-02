package com.aicrafthub.craft.domain.model

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/**
 * 스킬 애그리거트 루트.
 * 불변 객체로 상태 변경 시 새 인스턴스를 반환한다.
 * authorId는 UUID 타입으로 auth 모듈 의존을 방지한다.
 */
class Skill(
    id: SkillId,
    val authorId: UUID,
    val title: String,
    val description: String,
    val categoryId: CategoryId? = null,
    val tags: List<String> = emptyList(),
    val version: SemanticVersion = SemanticVersion.INITIAL,
    val status: SkillStatus = SkillStatus.DRAFT,
    val license: SkillLicense = SkillLicense.FREE_OPEN,
    val skillMd: String? = null,
    val qualityScore: QualityScore? = null,
    val avgRating: Double = 0.0,
    val reviewCount: Int = 0,
    val downloadCount: Int = 0,
    val thumbnailUrl: String? = null,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<SkillId>(id, createdAt, updatedAt) {
    /**
     * 메타데이터를 수정한다. DRAFT 상태에서만 가능.
     */
    fun updateMetadata(
        title: String = this.title,
        description: String = this.description,
        categoryId: CategoryId? = this.categoryId,
        tags: List<String> = this.tags,
        license: SkillLicense = this.license,
        thumbnailUrl: String? = this.thumbnailUrl,
    ): Skill =
        copy(
            title = title,
            description = description,
            categoryId = categoryId,
            tags = tags,
            license = license,
            thumbnailUrl = thumbnailUrl,
        )

    /**
     * SKILL.md 원본 텍스트를 업데이트한다.
     */
    fun updateSkillMd(content: String): Skill = copy(skillMd = content)

    /**
     * 게시한다 (DRAFT → PUBLISHED).
     */
    fun publish(): Skill = copy(status = SkillStatus.PUBLISHED)

    /**
     * 보관한다 (PUBLISHED → ARCHIVED).
     */
    fun archive(): Skill = copy(status = SkillStatus.ARCHIVED)

    /**
     * 초안으로 되돌린다 (PUBLISHED/ARCHIVED → DRAFT).
     */
    fun revertToDraft(): Skill = copy(status = SkillStatus.DRAFT)

    /**
     * 버전을 증가시킨다.
     */
    fun bumpVersion(type: BumpType): Skill = copy(version = version.bump(type))

    /**
     * 첫 게시 시 버전을 1.0.0으로 설정한다.
     */
    fun setFirstReleaseVersion(): Skill = copy(version = SemanticVersion.FIRST_RELEASE)

    /**
     * 품질 점수를 업데이트한다.
     */
    fun updateQualityScore(score: QualityScore): Skill = copy(qualityScore = score)

    private fun copy(
        title: String = this.title,
        description: String = this.description,
        categoryId: CategoryId? = this.categoryId,
        tags: List<String> = this.tags,
        version: SemanticVersion = this.version,
        status: SkillStatus = this.status,
        license: SkillLicense = this.license,
        skillMd: String? = this.skillMd,
        qualityScore: QualityScore? = this.qualityScore,
        thumbnailUrl: String? = this.thumbnailUrl,
    ): Skill =
        Skill(
            id = id,
            authorId = authorId,
            title = title,
            description = description,
            categoryId = categoryId,
            tags = tags,
            version = version,
            status = status,
            license = license,
            skillMd = skillMd,
            qualityScore = qualityScore,
            avgRating = avgRating,
            reviewCount = reviewCount,
            downloadCount = downloadCount,
            thumbnailUrl = thumbnailUrl,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        fun create(
            authorId: UUID,
            title: String,
            description: String,
            categoryId: CategoryId? = null,
            tags: List<String> = emptyList(),
            license: SkillLicense = SkillLicense.FREE_OPEN,
        ): Skill =
            Skill(
                id = SkillId.generate(),
                authorId = authorId,
                title = title,
                description = description,
                categoryId = categoryId,
                tags = tags,
                license = license,
            )
    }
}
