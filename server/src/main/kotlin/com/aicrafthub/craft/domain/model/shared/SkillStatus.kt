package com.aicrafthub.craft.domain.model.shared

/**
 * 스킬 상태. 상태 전이 규칙을 포함한다.
 * DRAFT → PUBLISHED → ARCHIVED, PUBLISHED → DRAFT (재편집), ARCHIVED → DRAFT
 */
enum class SkillStatus {
    DRAFT,
    PUBLISHED,
    ARCHIVED,
    ;

    fun canTransitionTo(target: SkillStatus): Boolean =
        when (this) {
            DRAFT -> target == PUBLISHED
            PUBLISHED -> target == ARCHIVED || target == DRAFT
            ARCHIVED -> target == DRAFT
        }
}
