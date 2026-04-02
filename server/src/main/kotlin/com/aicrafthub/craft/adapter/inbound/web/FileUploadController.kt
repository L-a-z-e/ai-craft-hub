package com.aicrafthub.craft.adapter.inbound.web

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.craft.adapter.inbound.web.dto.GenerateUploadUrlRequest
import com.aicrafthub.craft.adapter.inbound.web.dto.UploadUrlResponse
import com.aicrafthub.craft.application.dto.GenerateUploadUrlCommand
import com.aicrafthub.craft.application.port.inbound.GenerateUploadUrlUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 파일 업로드 URL 생성 API.
 */
@Tag(name = "Files", description = "파일 업로드 API")
@RestController
@RequestMapping("/api/v1/files")
class FileUploadController(
    private val generateUploadUrlUseCase: GenerateUploadUrlUseCase,
) {
    @Operation(summary = "업로드 URL 생성", description = "S3 pre-signed URL을 생성한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "URL 생성 성공")
    @PostMapping("/upload-url")
    fun generateUploadUrl(
        @AuthenticationPrincipal userId: String,
        @Valid @RequestBody request: GenerateUploadUrlRequest,
    ): ApiResponse<UploadUrlResponse> {
        val result =
            generateUploadUrlUseCase.generateUploadUrl(
                command =
                    GenerateUploadUrlCommand(
                        fileName = request.fileName,
                        contentType = request.contentType,
                        fileSize = request.fileSize,
                    ),
                authorId = UUID.fromString(userId),
            )
        return ApiResponse.success(UploadUrlResponse.from(result))
    }
}
