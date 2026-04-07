package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.dto.CreateSkillCommand
import com.aicrafthub.craft.application.dto.SkillResult
import com.aicrafthub.craft.application.port.inbound.CreateSkillUseCase
import com.aicrafthub.craft.application.port.outbound.CategoryRepository
import com.aicrafthub.craft.application.port.outbound.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.SkillRepository
import com.aicrafthub.craft.domain.exception.InvalidComponentException
import com.aicrafthub.craft.domain.model.CategoryId
import com.aicrafthub.craft.domain.model.ComponentType
import com.aicrafthub.craft.domain.model.Skill
import com.aicrafthub.craft.domain.model.SkillComponent
import com.aicrafthub.craft.domain.model.SkillLicense
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 스킬 생성 서비스.
 */
@Service
@Transactional
class CreateSkillService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
    private val categoryRepository: CategoryRepository,
) : CreateSkillUseCase {
    override fun create(
        command: CreateSkillCommand,
        authorId: UUID,
    ): SkillResult {
        val categoryId =
            command.categoryId?.let { id ->
                val catId = CategoryId(id)
                categoryRepository.findById(catId)
                    ?: throw IllegalArgumentException("존재하지 않는 카테고리: $id")
                catId
            }

        val license =
            runCatching { SkillLicense.valueOf(command.license) }
                .getOrElse { throw InvalidComponentException("유효하지 않은 라이선스: ${command.license}") }

        val skill =
            Skill.create(
                authorId = authorId,
                title = command.title,
                description = command.description,
                categoryId = categoryId,
                tags = command.tags,
                license = license,
                price = command.price,
                previewContent = command.previewContent,
            )
        val savedSkill = skillRepository.save(skill)

        val components = createTemplateComponents(command.templateType, savedSkill)
        components.forEach { skillComponentRepository.save(it) }

        return SkillResult.from(savedSkill, components)
    }

    private fun createTemplateComponents(
        templateType: String?,
        skill: Skill,
    ): List<SkillComponent> {
        if (templateType == null) return emptyList()

        return when (templateType) {
            TEMPLATE_PROMPT_ENGINEERING ->
                listOf(
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.PROMPT,
                        content = "여기에 프롬프트를 작성하세요.\n\n목표, 맥락, 제약조건을 포함해 주세요.",
                        orderIndex = 0,
                    ),
                )
            TEMPLATE_CONTEXT_BUILDER ->
                listOf(
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.CONTEXT,
                        content = "여기에 컨텍스트를 작성하세요.\n\n배경 정보, 참조 자료, 도메인 지식을 포함해 주세요.",
                        orderIndex = 0,
                    ),
                )
            TEMPLATE_TOOL_INTEGRATION ->
                listOf(
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.TOOL,
                        content = "여기에 도구 정의를 작성하세요.\n\n도구 이름, 설명, 파라미터를 정의해 주세요.",
                        orderIndex = 0,
                    ),
                )
            TEMPLATE_CODE_REVIEW ->
                listOf(
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.PROMPT,
                        content = "코드 리뷰 기준과 관점을 정의하세요.\n\n보안, 성능, 가독성, 아키텍처 등 리뷰 초점을 지정해 주세요.",
                        orderIndex = 0,
                    ),
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.CONTEXT,
                        content = "프로젝트의 코딩 규칙, 기술 스택, 아키텍처 패턴을 기술하세요.",
                        orderIndex = 1,
                    ),
                )
            TEMPLATE_DATA_ANALYSIS ->
                listOf(
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.PROMPT,
                        content = "분석 목표와 기대하는 인사이트를 정의하세요.\n\n데이터 유형, 분석 방법, 출력 형식을 지정해 주세요.",
                        orderIndex = 0,
                    ),
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.CONTEXT,
                        content = "데이터 스키마, 비즈니스 도메인, 사전 분석 결과를 기술하세요.",
                        orderIndex = 1,
                    ),
                )
            TEMPLATE_WRITING_ASSISTANT ->
                listOf(
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.PROMPT,
                        content = "글쓰기 스타일과 목적을 정의하세요.\n\n대상 독자, 톤, 분량, 구조를 지정해 주세요.",
                        orderIndex = 0,
                    ),
                )
            TEMPLATE_API_INTEGRATION ->
                listOf(
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.TOOL,
                        content = "연동할 API의 엔드포인트, 인증 방식, 요청/응답 스키마를 정의하세요.",
                        orderIndex = 0,
                    ),
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.CONTEXT,
                        content = "API 사용 목적, 비즈니스 로직, 에러 처리 방침을 기술하세요.",
                        orderIndex = 1,
                    ),
                )
            TEMPLATE_EDUCATION ->
                listOf(
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.PROMPT,
                        content = "교육 목표와 수준을 정의하세요.\n\n학습자 수준, 핵심 개념, 평가 기준을 지정해 주세요.",
                        orderIndex = 0,
                    ),
                    SkillComponent.create(
                        skillId = skill.id,
                        type = ComponentType.CONTEXT,
                        content = "교육 분야의 배경 지식, 선수 과목, 참고 자료를 기술하세요.",
                        orderIndex = 1,
                    ),
                )
            else -> emptyList()
        }
    }

    companion object {
        private const val TEMPLATE_PROMPT_ENGINEERING = "PROMPT_ENGINEERING"
        private const val TEMPLATE_CONTEXT_BUILDER = "CONTEXT_BUILDER"
        private const val TEMPLATE_TOOL_INTEGRATION = "TOOL_INTEGRATION"
        private const val TEMPLATE_CODE_REVIEW = "CODE_REVIEW"
        private const val TEMPLATE_DATA_ANALYSIS = "DATA_ANALYSIS"
        private const val TEMPLATE_WRITING_ASSISTANT = "WRITING_ASSISTANT"
        private const val TEMPLATE_API_INTEGRATION = "API_INTEGRATION"
        private const val TEMPLATE_EDUCATION = "EDUCATION"
    }
}
