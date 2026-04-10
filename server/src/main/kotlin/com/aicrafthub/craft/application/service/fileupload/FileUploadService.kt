package com.aicrafthub.craft.application.service.fileupload

import com.aicrafthub.craft.application.dto.fileupload.GenerateUploadUrlCommand
import com.aicrafthub.craft.application.dto.skill.UploadUrlResult
import com.aicrafthub.craft.application.port.inbound.fileupload.GenerateUploadUrlUseCase
import com.aicrafthub.craft.application.port.outbound.fileupload.FileStoragePort
import com.aicrafthub.craft.application.port.outbound.fileupload.FileUploadProperties
import org.springframework.stereotype.Service
import java.util.UUID

/**
 * 파일 업로드 URL 생성 서비스.
 */
@Service
class FileUploadService(
    private val fileStoragePort: FileStoragePort,
    private val fileUploadProperties: FileUploadProperties,
) : GenerateUploadUrlUseCase {
    override fun generateUploadUrl(
        command: GenerateUploadUrlCommand,
        authorId: UUID,
    ): UploadUrlResult {
        validateFileSize(command.fileSize)
        validateContentType(command.contentType)

        val extension = extractExtension(command.fileName)
        val key = "skills/$authorId/${UUID.randomUUID()}.$extension"

        val presignedInfo =
            fileStoragePort.generateUploadUrl(
                key = key,
                contentType = command.contentType,
                fileSize = command.fileSize,
            )

        return UploadUrlResult(
            uploadUrl = presignedInfo.uploadUrl,
            fileUrl = presignedInfo.fileUrl,
            expiresInSeconds = presignedInfo.expiresInSeconds,
        )
    }

    private fun validateFileSize(fileSize: Long) {
        require(fileSize > 0) { "파일 크기는 0보다 커야 합니다" }
        require(fileSize <= fileUploadProperties.maxFileSize) {
            "파일 크기 초과: ${fileSize}bytes (최대: ${fileUploadProperties.maxFileSize}bytes)"
        }
    }

    private fun validateContentType(contentType: String) {
        require(contentType in fileUploadProperties.allowedContentTypes) {
            "허용되지 않는 파일 형식: $contentType (허용: ${fileUploadProperties.allowedContentTypes.joinToString()})"
        }
    }

    private fun extractExtension(fileName: String): String {
        val lastDot = fileName.lastIndexOf('.')
        return if (lastDot >= 0) fileName.substring(lastDot + 1).lowercase() else "bin"
    }
}
