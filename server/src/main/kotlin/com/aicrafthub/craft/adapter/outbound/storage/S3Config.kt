package com.aicrafthub.craft.adapter.outbound.storage

import com.aicrafthub.craft.application.port.outbound.fileupload.FileUploadProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import java.net.URI

/**
 * S3/MinIO 클라이언트 설정.
 */
@Configuration
class S3Config(
    private val s3Properties: S3Properties,
) {
    @Bean
    fun s3Client(): S3Client {
        val credentials =
            AwsBasicCredentials.create(
                s3Properties.accessKey,
                s3Properties.secretKey,
            )
        return S3Client
            .builder()
            .endpointOverride(URI.create(s3Properties.endpoint))
            .region(Region.of(s3Properties.region))
            .credentialsProvider(StaticCredentialsProvider.create(credentials))
            .forcePathStyle(true)
            .build()
    }

    @Bean
    fun fileUploadProperties(): FileUploadProperties =
        object : FileUploadProperties {
            override val maxFileSize: Long = s3Properties.maxFileSize
            override val allowedContentTypes: List<String> = s3Properties.allowedContentTypes
        }

    @Bean
    fun s3Presigner(): S3Presigner {
        val credentials =
            AwsBasicCredentials.create(
                s3Properties.accessKey,
                s3Properties.secretKey,
            )
        return S3Presigner
            .builder()
            .endpointOverride(URI.create(s3Properties.endpoint))
            .region(Region.of(s3Properties.region))
            .credentialsProvider(StaticCredentialsProvider.create(credentials))
            .build()
    }
}
