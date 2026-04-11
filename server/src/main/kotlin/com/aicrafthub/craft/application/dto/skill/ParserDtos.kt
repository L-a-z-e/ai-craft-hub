package com.aicrafthub.craft.application.dto.skill

/**
 * SKILL.md 파싱 결과.
 */
data class SkillMdParseResult(
    val metadata: SkillMdMetadata,
    val components: List<ParsedComponent>,
)

/**
 * SKILL.md 메타데이터.
 */
data class SkillMdMetadata(
    val name: String,
    val description: String,
    val version: String? = null,
    val author: String? = null,
    val license: String? = null,
    val category: String? = null,
    val tags: List<String> = emptyList(),
    val modelCompatibility: List<String> = emptyList(),
)

/**
 * 파싱된 컴포넌트.
 */
data class ParsedComponent(
    val type: String,
    val content: String,
)
