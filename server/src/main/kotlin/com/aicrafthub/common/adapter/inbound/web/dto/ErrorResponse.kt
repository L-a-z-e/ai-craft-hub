package com.aicrafthub.common.adapter.inbound.web.dto

import com.fasterxml.jackson.annotation.JsonInclude
import java.time.Instant

/**
 * 표준 에러 응답. packages/shared의 ErrorResponse 타입과 일관된 구조.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ErrorResponse(
    val code: String,
    val message: String,
    val timestamp: String = Instant.now().toString(),
    val path: String? = null,
    val details: List<FieldError>? = null,
)

/**
 * 필드 단위 유효성 검사 에러 상세.
 */
data class FieldError(
    val field: String,
    val message: String,
    val rejectedValue: Any? = null,
)
