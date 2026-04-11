package com.aicrafthub.craft.adapter.config

import com.aicrafthub.craft.application.port.outbound.skill.SkillTemplateComponent
import com.aicrafthub.craft.application.port.outbound.skill.SkillTemplateDefinition
import com.aicrafthub.craft.application.port.outbound.skill.SkillTemplatePort
import org.springframework.boot.context.properties.ConfigurationProperties

/**
 * YAML 설정 파일에서 로드되는 스킬 템플릿 정의.
 * skill-templates.yml에서 관리.
 * SkillTemplatePort를 구현하여 application 레이어에 템플릿 정보를 제공한다.
 */
@ConfigurationProperties(prefix = "skill")
data class SkillTemplateProperties(
    val templates: Map<String, TemplateDefinition> = emptyMap(),
) : SkillTemplatePort {
    override fun findTemplate(templateType: String): SkillTemplateDefinition? {
        val definition = templates[templateType] ?: return null
        return SkillTemplateDefinition(
            components = definition.components.map { SkillTemplateComponent(type = it.type, content = it.content) },
        )
    }

    data class TemplateDefinition(
        val components: List<TemplateComponent> = emptyList(),
    )

    data class TemplateComponent(
        val type: String,
        val content: String,
    )
}
