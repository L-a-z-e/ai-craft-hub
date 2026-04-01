package com.aicrafthub.common.adapter.inbound.web.dto

import com.fasterxml.jackson.annotation.JsonInclude

/**
 * 표준 API 응답 래퍼. packages/shared의 ApiResponse 타입과 일관된 구조.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val error: ErrorResponse? = null,
) {
    companion object {
        fun <T> success(data: T): ApiResponse<T> = ApiResponse(success = true, data = data)

        fun <T> success(): ApiResponse<T> = ApiResponse(success = true)

        fun error(error: ErrorResponse): ApiResponse<Nothing> = ApiResponse(success = false, error = error)
    }
}
