package com.aicrafthub.craft.adapter.outbound.parser

import com.aicrafthub.craft.application.dto.skill.ParsedComponent
import com.aicrafthub.craft.application.dto.skill.SkillMdMetadata
import com.aicrafthub.craft.application.dto.skill.SkillMdParseResult
import com.aicrafthub.craft.application.port.outbound.skill.SkillMdParserPort
import com.aicrafthub.craft.domain.exception.SkillMdParseException
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.skill.Skill
import org.springframework.stereotype.Component
import org.yaml.snakeyaml.Yaml

/**
 * SKILL.md 파서 Adapter.
 * YAML frontmatter + Markdown body를 파싱/생성한다.
 */
@Component
class SkillMdParserAdapter : SkillMdParserPort {
    override fun parse(content: String): SkillMdParseResult {
        try {
            val (frontmatter, body) = splitFrontmatter(content)
            val metadata = parseFrontmatter(frontmatter)
            val components = parseBody(body)
            return SkillMdParseResult(
                metadata = metadata,
                components = components,
            )
        } catch (e: SkillMdParseException) {
            throw e
        } catch (e: Exception) {
            throw SkillMdParseException("SKILL.md 파싱 실패: ${e.message}")
        }
    }

    override fun generate(
        skill: Skill,
        components: List<SkillComponent>,
    ): String {
        val metadataMap = buildMetadataMap(skill)
        val yamlContent = Yaml().dump(metadataMap)
        val body = buildBody(components)
        return "---\n$yamlContent---\n\n$body"
    }

    /**
     * frontmatter(--- 사이)와 body를 분리한다.
     */
    private fun splitFrontmatter(content: String): Pair<String, String> {
        val trimmed = content.trim()
        if (!trimmed.startsWith("---")) {
            throw SkillMdParseException("SKILL.md는 '---'로 시작하는 YAML frontmatter가 필요합니다")
        }

        val secondDelimiter = trimmed.indexOf("---", 3)
        if (secondDelimiter == -1) {
            throw SkillMdParseException("YAML frontmatter의 닫는 '---'를 찾을 수 없습니다")
        }

        val frontmatter = trimmed.substring(3, secondDelimiter).trim()
        val body = trimmed.substring(secondDelimiter + 3).trim()
        return Pair(frontmatter, body)
    }

    /**
     * YAML frontmatter를 파싱하여 메타데이터를 추출한다.
     */
    @Suppress("UNCHECKED_CAST")
    private fun parseFrontmatter(frontmatter: String): SkillMdMetadata {
        val data: Map<String, Any> =
            Yaml().load(frontmatter)
                ?: throw SkillMdParseException("빈 YAML frontmatter입니다")

        val name =
            data["name"]?.toString()
                ?: throw SkillMdParseException("필수 필드 'name'이 없습니다")

        val description =
            data["description"]?.toString()
                ?: throw SkillMdParseException("필수 필드 'description'이 없습니다")

        return SkillMdMetadata(
            name = name,
            description = description,
            version = data["version"]?.toString(),
            author = data["author"]?.toString(),
            license = data["license"]?.toString(),
            category = data["category"]?.toString(),
            tags = (data["tags"] as? List<*>)?.map { it.toString() } ?: emptyList(),
            modelCompatibility =
                (data["model_compatibility"] as? List<*>)?.map { it.toString() }
                    ?: emptyList(),
        )
    }

    /**
     * Markdown body에서 ## 헤딩을 기준으로 컴포넌트를 추출한다.
     */
    private fun parseBody(body: String): List<ParsedComponent> {
        if (body.isBlank()) return emptyList()

        val components = mutableListOf<ParsedComponent>()
        val sections = body.split(Regex("(?=^## )", RegexOption.MULTILINE))

        for (section in sections) {
            val trimmed = section.trim()
            if (trimmed.isBlank() || !trimmed.startsWith("## ")) continue

            val firstNewline = trimmed.indexOf('\n')
            if (firstNewline == -1) continue

            val heading = trimmed.substring(3, firstNewline).trim()
            val sectionContent = trimmed.substring(firstNewline + 1).trim()

            components.add(
                ParsedComponent(
                    type = heading.uppercase(),
                    content = sectionContent,
                ),
            )
        }

        return components
    }

    /**
     * 스킬 도메인 모델에서 YAML frontmatter용 맵을 생성한다.
     */
    private fun buildMetadataMap(skill: Skill): Map<String, Any?> {
        val map = linkedMapOf<String, Any?>()
        map["name"] = skill.title
        map["description"] = skill.description
        map["version"] = skill.version.value
        map["license"] = skill.license.name
        if (skill.tags.isNotEmpty()) {
            map["tags"] = skill.tags
        }
        return map.filterValues { it != null }
    }

    /**
     * 컴포넌트 목록에서 Markdown body를 생성한다.
     */
    private fun buildBody(components: List<SkillComponent>): String =
        components
            .sortedBy { it.orderIndex }
            .joinToString("\n\n") { component ->
                "## ${component.type.name}\n${component.content}"
            }
}
