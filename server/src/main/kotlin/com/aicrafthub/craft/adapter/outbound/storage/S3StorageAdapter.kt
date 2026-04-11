package com.aicrafthub.craft.adapter.outbound.storage

import com.aicrafthub.craft.application.port.outbound.fileupload.FileStoragePort
import com.aicrafthub.craft.application.port.outbound.fileupload.PresignedUrlInfo
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest

/**
 * S3/MinIO 파일 저장소 Adapter. FileStoragePort를 구현한다.
 * key는 Service 레이어에서 구성하여 전달한다.
 */
@Component
class S3StorageAdapter(
    private val s3Client: S3Client,
    private val s3Presigner: S3Presigner,
    private val s3Properties: S3Properties,
) : FileStoragePort {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun generateUploadUrl(
        key: String,
        contentType: String,
        fileSize: Long,
    ): PresignedUrlInfo {
        val putObjectRequest =
            PutObjectRequest
                .builder()
                .bucket(s3Properties.bucket)
                .key(key)
                .contentType(contentType)
                .contentLength(fileSize)
                .build()

        val presignRequest =
            PutObjectPresignRequest
                .builder()
                .signatureDuration(s3Properties.presignedUrlExpiry)
                .putObjectRequest(putObjectRequest)
                .build()

        val presigned = s3Presigner.presignPutObject(presignRequest)
        val fileUrl = "${s3Properties.endpoint}/${s3Properties.bucket}/$key"

        log.info("action=generateUploadUrl, key={}", key)
        return PresignedUrlInfo(
            uploadUrl = presigned.url().toString(),
            fileUrl = fileUrl,
            expiresInSeconds = s3Properties.presignedUrlExpiry.seconds,
        )
    }

    override fun generateDownloadUrl(key: String): String {
        val getObjectRequest =
            GetObjectRequest
                .builder()
                .bucket(s3Properties.bucket)
                .key(key)
                .build()

        val presignRequest =
            GetObjectPresignRequest
                .builder()
                .signatureDuration(s3Properties.presignedUrlExpiry)
                .getObjectRequest(getObjectRequest)
                .build()

        val presigned = s3Presigner.presignGetObject(presignRequest)
        return presigned.url().toString()
    }

    override fun deleteFile(key: String) {
        val deleteRequest =
            DeleteObjectRequest
                .builder()
                .bucket(s3Properties.bucket)
                .key(key)
                .build()

        s3Client.deleteObject(deleteRequest)
        log.info("action=deleteFile, key={}", key)
    }
}
