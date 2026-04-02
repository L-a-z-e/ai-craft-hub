package com.aicrafthub.craft.application.dto

import java.util.UUID

/**
 * 스킬 컴포넌트 생성 커맨드.
 */
data class CreateComponentCommand(
    val skillId: UUID,
    val type: String,
    val content: String,
    val orderIndex: Int,
)

/**
 * 스킬 컴포넌트 수정 커맨드.
 */
data class UpdateComponentCommand(
    val componentId: UUID,
    val content: String? = null,
    val orderIndex: Int? = null,
)

/**
 * 파일 업로드 URL 생성 커맨드.
 */
data class GenerateUploadUrlCommand(
    val fileName: String,
    val contentType: String,
    val fileSize: Long,
)
