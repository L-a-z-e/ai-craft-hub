package com.aicrafthub.notification.adapter.inbound.web

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.notification.adapter.inbound.web.dto.NotificationPageResponse
import com.aicrafthub.notification.adapter.inbound.web.dto.NotificationResponse
import com.aicrafthub.notification.adapter.inbound.web.dto.UnreadCountResponse
import com.aicrafthub.notification.application.port.inbound.GetNotificationsUseCase
import com.aicrafthub.notification.application.port.inbound.MarkNotificationReadUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 알림 조회, 읽음 처리 API.
 */
@Tag(name = "Notifications", description = "알림 관리 API")
@RestController
@RequestMapping("/api/v1/notifications")
class NotificationController(
    private val getNotificationsUseCase: GetNotificationsUseCase,
    private val markNotificationReadUseCase: MarkNotificationReadUseCase,
) {
    @Operation(summary = "알림 목록 조회", description = "사용자의 알림 목록을 페이지네이션으로 조회한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    fun getNotifications(
        @AuthenticationPrincipal userId: String,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<NotificationPageResponse> {
        val result = getNotificationsUseCase.getByUserId(UUID.fromString(userId), page, size)
        return ApiResponse.success(
            NotificationPageResponse(
                items = result.content.map { NotificationResponse.from(it) },
                page = result.number,
                size = result.size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }

    @Operation(summary = "미읽음 알림 수", description = "미읽음 알림 수를 반환한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/unread-count")
    fun getUnreadCount(
        @AuthenticationPrincipal userId: String,
    ): ApiResponse<UnreadCountResponse> {
        val count = getNotificationsUseCase.getUnreadCount(UUID.fromString(userId))
        return ApiResponse.success(UnreadCountResponse(count))
    }

    @Operation(summary = "알림 읽음 처리", description = "특정 알림을 읽음으로 표시한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "204", description = "읽음 처리 성공")
    @PatchMapping("/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun markAsRead(
        @AuthenticationPrincipal userId: String,
        @PathVariable id: UUID,
    ) {
        markNotificationReadUseCase.markAsRead(id, UUID.fromString(userId))
    }

    @Operation(summary = "전체 읽음 처리", description = "사용자의 모든 알림을 읽음으로 표시한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "204", description = "전체 읽음 처리 성공")
    @PatchMapping("/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun markAllAsRead(
        @AuthenticationPrincipal userId: String,
    ) {
        markNotificationReadUseCase.markAllAsRead(UUID.fromString(userId))
    }
}
