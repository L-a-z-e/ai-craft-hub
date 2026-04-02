package com.aicrafthub.craft.adapter.outbound.storage

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

/**
 * S3/MinIO 스토리지 설정.
 */
@ConfigurationProperties(prefix = "app.storage.s3")
data class S3Properties(
    val endpoint: String = "http://localhost:9000",
    val region: String = "us-east-1",
    val bucket: String = "aicrafthub",
    val accessKey: String = "minioadmin",
    val secretKey: String = "minioadmin",
    val presignedUrlExpiry: Duration = Duration.ofMinutes(15),
    val maxFileSize: Long = 10_485_760,
    val allowedContentTypes: List<String> =
        listOf(
            "image/jpeg",
            "image/png",
            "image/webp",
            "text/markdown",
            "text/plain",
        ),
)
