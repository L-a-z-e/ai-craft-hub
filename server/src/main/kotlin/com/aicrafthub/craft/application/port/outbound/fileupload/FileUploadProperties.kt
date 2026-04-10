package com.aicrafthub.craft.application.port.outbound.fileupload

/**
 * 파일 업로드 설정 포트. Adapter가 구현한다.
 */
interface FileUploadProperties {
    val maxFileSize: Long

    val allowedContentTypes: List<String>
}
