package com.aicrafthub.craft.application.dto.fileupload

/**
 * 파일 업로드 URL 생성 커맨드.
 */
data class GenerateUploadUrlCommand(
    val fileName: String,
    val contentType: String,
    val fileSize: Long,
)
