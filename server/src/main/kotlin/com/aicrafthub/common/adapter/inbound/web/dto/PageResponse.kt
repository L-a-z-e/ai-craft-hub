package com.aicrafthub.common.adapter.inbound.web.dto

import org.springframework.data.domain.Page

/**
 * 페이지네이션 응답. packages/shared의 PageResponse 타입과 일관된 구조.
 */
data class PageResponse<T>(
    val items: List<T>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
) {
    companion object {
        fun <T : Any> from(page: Page<T>): PageResponse<T> =
            PageResponse(
                items = page.content,
                page = page.number,
                size = page.size,
                totalElements = page.totalElements,
                totalPages = page.totalPages,
            )
    }
}
