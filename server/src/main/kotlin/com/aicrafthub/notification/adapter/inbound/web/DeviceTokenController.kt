package com.aicrafthub.notification.adapter.inbound.web

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.notification.adapter.inbound.web.dto.DeviceTokenResponse
import com.aicrafthub.notification.adapter.inbound.web.dto.RegisterDeviceTokenRequest
import com.aicrafthub.notification.application.port.inbound.RegisterDeviceTokenUseCase
import com.aicrafthub.notification.application.port.inbound.UnregisterDeviceTokenUseCase
import com.aicrafthub.notification.domain.model.DevicePlatform
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 디바이스 토큰 관리 API.
 * 모바일 앱에서 푸시 알림용 토큰을 등록/해제한다.
 */
@Tag(name = "DeviceToken", description = "디바이스 토큰 관리 API")
@RestController
@RequestMapping("/api/v1/device-tokens")
class DeviceTokenController(
    private val registerDeviceTokenUseCase: RegisterDeviceTokenUseCase,
    private val unregisterDeviceTokenUseCase: UnregisterDeviceTokenUseCase,
) {
    @Operation(summary = "디바이스 토큰 등록", description = "모바일 푸시 알림용 디바이스 토큰을 등록한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "201", description = "등록 성공")
    @SwaggerApiResponse(responseCode = "400", description = "잘못된 요청")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun registerToken(
        @AuthenticationPrincipal userId: String,
        @Valid @RequestBody request: RegisterDeviceTokenRequest,
    ): ApiResponse<DeviceTokenResponse> {
        val parsedUserId =
            runCatching { UUID.fromString(userId) }
                .getOrElse { throw BusinessException(CommonErrorCode.INVALID_INPUT) }

        val platform =
            runCatching { DevicePlatform.valueOf(request.platform.uppercase()) }
                .getOrElse { throw BusinessException(CommonErrorCode.INVALID_INPUT) }

        val deviceToken =
            registerDeviceTokenUseCase.register(
                userId = parsedUserId,
                token = request.token,
                platform = platform,
            )

        return ApiResponse.success(
            DeviceTokenResponse(
                id = deviceToken.id.value,
                token = deviceToken.token,
                platform = deviceToken.platform.name,
            ),
        )
    }

    @Operation(summary = "디바이스 토큰 해제", description = "등록된 디바이스 토큰을 해제한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "204", description = "해제 성공")
    @DeleteMapping("/{token}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun unregisterToken(
        @AuthenticationPrincipal userId: String,
        @PathVariable token: String,
    ) {
        val parsedUserId =
            runCatching { UUID.fromString(userId) }
                .getOrElse { throw BusinessException(CommonErrorCode.INVALID_INPUT) }

        unregisterDeviceTokenUseCase.unregister(
            userId = parsedUserId,
            token = token,
        )
    }
}
