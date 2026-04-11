package com.aicrafthub.craft.application.port.outbound.skill

/**
 * 스킬 템플릿 조회 Output Port.
 * 템플릿 타입별 컴포넌트 정의를 제공한다.
 */
interface SkillTemplatePort {
    fun findTemplate(templateType: String): SkillTemplateDefinition?
}

/** 템플릿 정의 */
data class SkillTemplateDefinition(
    val components: List<SkillTemplateComponent> = emptyList(),
)

/** 템플릿 컴포넌트 */
data class SkillTemplateComponent(
    val type: String,
    val content: String,
)
