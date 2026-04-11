package com.aicrafthub.craft.application.dto.skill

import java.math.BigDecimal
import java.util.UUID

/**
 * 스킬 생성 커맨드.
 */
data class CreateSkillCommand(
    val title: String,
    val description: String,
    val categoryId: UUID? = null,
    val tags: List<String> = emptyList(),
    val license: String,
    val price: BigDecimal? = null,
    val previewContent: String? = null,
    val templateType: String? = null,
)

/**
 * 스킬 메타데이터 수정 커맨드.
 */
data class UpdateSkillCommand(
    val skillId: UUID,
    val title: String? = null,
    val description: String? = null,
    val categoryId: UUID? = null,
    val tags: List<String>? = null,
    val license: String? = null,
    val price: BigDecimal? = null,
    val previewContent: String? = null,
    val thumbnailUrl: String? = null,
)

/**
 * SKILL.md 원본 텍스트 수정 커맨드.
 */
data class UpdateSkillMdCommand(
    val skillId: UUID,
    val content: String,
)

/**
 * 스킬 게시 커맨드.
 */
data class PublishSkillCommand(
    val skillId: UUID,
)

/**
 * 스킬 보관(아카이브) 커맨드.
 */
data class ArchiveSkillCommand(
    val skillId: UUID,
)

/**
 * 스킬 버전 생성 커맨드.
 */
data class CreateVersionCommand(
    val skillId: UUID,
    val changelog: String? = null,
    val bumpType: String,
)

/**
 * SKILL.md 임포트 커맨드.
 */
data class ImportSkillMdCommand(
    val content: String,
)
