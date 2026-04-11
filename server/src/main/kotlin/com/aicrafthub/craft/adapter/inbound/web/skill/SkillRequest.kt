package com.aicrafthub.craft.adapter.inbound.web.skill

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.util.UUID

@Schema(description = "스킬 생성 요청")
data class CreateSkillRequest(
    @field:Schema(description = "스킬 제목 (1~200자)", example = "코드 리뷰 도우미")
    @field:NotBlank
    @field:Size(max = 200)
    val title: String,
    @field:Schema(description = "스킬 설명 (최대 1000자)", example = "코드 리뷰를 자동화하는 AI 스킬")
    @field:NotBlank
    @field:Size(max = 1000)
    val description: String,
    @field:Schema(description = "카테고리 ID")
    val categoryId: UUID? = null,
    @field:Schema(description = "태그 목록", example = "[\"code-review\", \"automation\"]")
    val tags: List<String> = emptyList(),
    @field:Schema(description = "라이선스", example = "FREE_OPEN")
    @field:NotBlank
    val license: String,
    @field:Schema(description = "가격 (null = 무료)", example = "5000")
    val price: BigDecimal? = null,
    @field:Schema(description = "미리보기 콘텐츠")
    val previewContent: String? = null,
    @field:Schema(description = "템플릿 유형 (basic, advanced 등)")
    val templateType: String? = null,
)

@Schema(description = "스킬 메타데이터 수정 요청")
data class UpdateSkillRequest(
    @field:Schema(description = "스킬 제목 (1~200자)")
    @field:Size(max = 200)
    val title: String? = null,
    @field:Schema(description = "스킬 설명 (최대 1000자)")
    @field:Size(max = 1000)
    val description: String? = null,
    @field:Schema(description = "카테고리 ID")
    val categoryId: UUID? = null,
    @field:Schema(description = "태그 목록")
    val tags: List<String>? = null,
    @field:Schema(description = "라이선스")
    val license: String? = null,
    @field:Schema(description = "가격 (null = 무료)")
    val price: BigDecimal? = null,
    @field:Schema(description = "미리보기 콘텐츠")
    val previewContent: String? = null,
    @field:Schema(description = "썸네일 URL")
    val thumbnailUrl: String? = null,
)

@Schema(description = "SKILL.md 원본 수정 요청")
data class UpdateSkillMdRequest(
    @field:Schema(description = "SKILL.md 원본 텍스트 (최대 50000자)")
    @field:NotBlank
    @field:Size(max = 50000)
    val content: String,
)
