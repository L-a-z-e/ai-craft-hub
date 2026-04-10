package com.aicrafthub.craft.adapter.inbound.web.fileupload

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive

@Schema(description = "파일 업로드 URL 생성 요청")
data class GenerateUploadUrlRequest(
    @field:Schema(description = "파일명", example = "thumbnail.png")
    @field:NotBlank
    val fileName: String,
    @field:Schema(description = "콘텐츠 타입", example = "image/png")
    @field:NotBlank
    val contentType: String,
    @field:Schema(description = "파일 크기 (bytes)", example = "1048576")
    @field:Positive
    val fileSize: Long,
)
