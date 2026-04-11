package com.aicrafthub.craft.application.port.outbound.fileupload

/**
 * 파일 저장소 포트. S3 등 외부 스토리지 Adapter가 구현한다.
 */
interface FileStoragePort {
    fun generateUploadUrl(
        key: String,
        contentType: String,
        fileSize: Long,
    ): PresignedUrlInfo

    fun generateDownloadUrl(key: String): String

    fun deleteFile(key: String)
}

/**
 * Pre-signed URL 정보.
 */
data class PresignedUrlInfo(
    val uploadUrl: String,
    val fileUrl: String,
    val expiresInSeconds: Long,
)
