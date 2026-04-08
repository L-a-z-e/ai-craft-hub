package com.aicrafthub.notification.adapter.inbound.web.dto

import com.aicrafthub.notification.application.dto.NotificationResult
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

/**
 * 알림 응답 DTO.
 */
@Schema(description = "알림 응답")
data class NotificationResponse(
    @Schema(description = "알림 ID")
    val id: UUID,
    @Schema(description = "알림 유형", example = "PURCHASE_COMPLETE")
    val type: String,
    @Schema(description = "알림 제목", example = "구매 완료")
    val title: String,
    @Schema(description = "알림 내용")
    val message: String,
    @Schema(description = "참조 리소스 ID")
    val referenceId: String?,
    @Schema(description = "참조 리소스 유형", example = "TRANSACTION")
    val referenceType: String?,
    @Schema(description = "액션 URL")
    val actionUrl: String?,
    @Schema(description = "읽음 여부")
    val isRead: Boolean,
    @Schema(description = "읽은 일시")
    val readAt: Instant?,
    @Schema(description = "생성 일시")
    val createdAt: Instant,
) {
    companion object {
        fun from(result: NotificationResult): NotificationResponse =
            NotificationResponse(
                id = result.id,
                type = result.type,
                title = result.title,
                message = result.message,
                referenceId = result.referenceId,
                referenceType = result.referenceType,
                actionUrl = result.actionUrl,
                isRead = result.isRead,
                readAt = result.readAt,
                createdAt = result.createdAt,
            )
    }
}

/**
 * 미읽음 알림 수 응답.
 */
@Schema(description = "미읽음 알림 수")
data class UnreadCountResponse(
    @Schema(description = "미읽음 수", example = "3")
    val count: Long,
)

/**
 * 알림 페이지 응답.
 */
@Schema(description = "알림 페이지 응답")
data class NotificationPageResponse(
    @Schema(description = "알림 목록")
    val items: List<NotificationResponse>,
    @Schema(description = "페이지 번호")
    val page: Int,
    @Schema(description = "페이지 크기")
    val size: Int,
    @Schema(description = "전체 요소 수")
    val totalElements: Long,
    @Schema(description = "전체 페이지 수")
    val totalPages: Int,
)
