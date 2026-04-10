package com.aicrafthub.craft.domain.model.shared

/**
 * 스킬 버전 식별자. DB 내부 BIGSERIAL PK 기반.
 * 외부에 노출되지 않으므로 Long으로 관리한다.
 */
@JvmInline
value class SkillVersionId(
    val value: Long,
) {
    companion object {
        fun generate(): SkillVersionId = SkillVersionId(0L)
    }

    override fun toString(): String = value.toString()
}
