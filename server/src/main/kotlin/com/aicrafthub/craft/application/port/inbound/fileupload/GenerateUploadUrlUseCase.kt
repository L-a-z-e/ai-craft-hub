package com.aicrafthub.craft.application.port.inbound.fileupload

import com.aicrafthub.craft.application.dto.fileupload.GenerateUploadUrlCommand
import com.aicrafthub.craft.application.dto.skill.UploadUrlResult
import java.util.UUID

/**
 * 파일 업로드용 pre-signed URL을 생성한다.
 *
 * 파일 크기(최대 10MB)와 콘텐츠 타입을 검증한다.
 */
interface GenerateUploadUrlUseCase {
    fun generateUploadUrl(
        command: GenerateUploadUrlCommand,
        authorId: UUID,
    ): UploadUrlResult
}
