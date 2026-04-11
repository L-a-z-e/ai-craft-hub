package com.aicrafthub.craft.domain.model.shared

/**
 * 스킬 라이선스 유형.
 */
enum class SkillLicense {
    FREE_OPEN,
    FREE_NO_MODIFY,
    FREE_NON_COMMERCIAL,
    PAID_PERSONAL,
    PAID_COMMERCIAL,
    CUSTOM,
    ;

    val isFree: Boolean
        get() = this in listOf(FREE_OPEN, FREE_NO_MODIFY, FREE_NON_COMMERCIAL)
}
