package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.dto.fileupload.GenerateUploadUrlCommand
import com.aicrafthub.craft.application.port.outbound.fileupload.FileStoragePort
import com.aicrafthub.craft.application.port.outbound.fileupload.FileUploadProperties
import com.aicrafthub.craft.application.port.outbound.fileupload.PresignedUrlInfo
import com.aicrafthub.craft.application.service.fileupload.FileUploadService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("FileUploadService")
class FileUploadServiceTest {
    private val fileStoragePort = mockk<FileStoragePort>()
    private val fileUploadProperties = mockk<FileUploadProperties>()
    private lateinit var service: FileUploadService

    private val authorId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service =
            FileUploadService(
                fileStoragePort = fileStoragePort,
                fileUploadProperties = fileUploadProperties,
            )
        // 기본 설정: 최대 10MB, 허용 타입 목록
        every { fileUploadProperties.maxFileSize } returns 10 * 1024 * 1024L
        every { fileUploadProperties.allowedContentTypes } returns
            listOf(
                "image/png",
                "image/jpeg",
                "image/gif",
                "image/webp",
            )
    }

    @Nested
    @DisplayName("파일 업로드 URL 생성")
    inner class GenerateUploadUrl {
        @Test
        fun `should_generatePresignedUrl_when_validRequest`() {
            val command =
                createCommand(
                    fileName = "thumbnail.png",
                    contentType = "image/png",
                    fileSize = 1024L,
                )
            val expectedPresigned =
                PresignedUrlInfo(
                    uploadUrl = "https://s3.example.com/upload-url",
                    fileUrl = "https://s3.example.com/file-url",
                    expiresInSeconds = 300L,
                )
            every {
                fileStoragePort.generateUploadUrl(
                    key = any(),
                    contentType = "image/png",
                    fileSize = 1024L,
                )
            } returns expectedPresigned

            val result = service.generateUploadUrl(command, authorId)

            assertNotNull(result)
            assertEquals("https://s3.example.com/upload-url", result.uploadUrl)
            assertEquals("https://s3.example.com/file-url", result.fileUrl)
            assertEquals(300L, result.expiresInSeconds)
            verify(exactly = 1) {
                fileStoragePort.generateUploadUrl(
                    key = match { it.startsWith("skills/$authorId/") && it.endsWith(".png") },
                    contentType = "image/png",
                    fileSize = 1024L,
                )
            }
        }

        @Test
        fun `should_throw_when_invalidContentType`() {
            val command =
                createCommand(
                    fileName = "malware.exe",
                    contentType = "application/octet-stream",
                    fileSize = 1024L,
                )

            val ex =
                assertThrows<IllegalArgumentException> {
                    service.generateUploadUrl(command, authorId)
                }
            assert(ex.message!!.contains("application/octet-stream"))
            verify(exactly = 0) { fileStoragePort.generateUploadUrl(any(), any(), any()) }
        }

        @Test
        fun `should_throw_when_exceedsMaxSize`() {
            val command =
                createCommand(
                    fileName = "large.png",
                    contentType = "image/png",
                    fileSize = 11 * 1024 * 1024L, // 11MB — 최대(10MB) 초과
                )

            val ex =
                assertThrows<IllegalArgumentException> {
                    service.generateUploadUrl(command, authorId)
                }
            assert(ex.message!!.contains("파일 크기 초과"))
            verify(exactly = 0) { fileStoragePort.generateUploadUrl(any(), any(), any()) }
        }

        @Test
        fun `should_throw_when_fileSizeIsZero`() {
            val command =
                createCommand(
                    fileName = "empty.png",
                    contentType = "image/png",
                    fileSize = 0L,
                )

            assertThrows<IllegalArgumentException> {
                service.generateUploadUrl(command, authorId)
            }
        }

        @Test
        fun `should_useCorrectExtension_when_fileNameHasDot`() {
            val command =
                createCommand(
                    fileName = "photo.jpeg",
                    contentType = "image/jpeg",
                    fileSize = 512L,
                )
            every {
                fileStoragePort.generateUploadUrl(
                    key = any(),
                    contentType = "image/jpeg",
                    fileSize = 512L,
                )
            } returns
                PresignedUrlInfo(
                    uploadUrl = "https://s3.example.com/url",
                    fileUrl = "https://s3.example.com/file",
                    expiresInSeconds = 300L,
                )

            service.generateUploadUrl(command, authorId)

            verify {
                fileStoragePort.generateUploadUrl(
                    key = match { it.endsWith(".jpeg") },
                    contentType = any(),
                    fileSize = any(),
                )
            }
        }
    }

    private fun createCommand(
        fileName: String = "test.png",
        contentType: String = "image/png",
        fileSize: Long = 1024L,
    ): GenerateUploadUrlCommand =
        GenerateUploadUrlCommand(
            fileName = fileName,
            contentType = contentType,
            fileSize = fileSize,
        )
}
