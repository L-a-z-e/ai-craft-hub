package com.aicrafthub.notification.application.service.devicetoken

import com.aicrafthub.notification.application.port.inbound.devicetoken.RegisterDeviceTokenUseCase
import com.aicrafthub.notification.application.port.inbound.devicetoken.UnregisterDeviceTokenUseCase
import com.aicrafthub.notification.application.port.outbound.devicetoken.DeviceTokenRepository
import com.aicrafthub.notification.domain.model.devicetoken.DevicePlatform
import com.aicrafthub.notification.domain.model.devicetoken.DeviceToken
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 디바이스 토큰 관리 서비스.
 * 모바일 푸시 알림을 위한 디바이스 토큰 등록/해제를 처리한다.
 */
@Service
@Transactional
class DeviceTokenService(
    private val deviceTokenRepository: DeviceTokenRepository,
) : RegisterDeviceTokenUseCase,
    UnregisterDeviceTokenUseCase {
    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * 디바이스 토큰을 등록한다.
     * 동일 토큰이 이미 존재하면 userId를 업데이트한다 (기기 양도 대응).
     */
    override fun register(
        userId: UUID,
        token: String,
        platform: DevicePlatform,
    ): DeviceToken {
        val existing = deviceTokenRepository.findByToken(token)

        if (existing != null) {
            // 동일 토큰이 같은 사용자에게 이미 등록된 경우 그대로 반환
            if (existing.userId == userId) {
                log.debug("action=device_token_already_registered, userId={}", userId)
                return existing
            }
            // 다른 사용자에게 등록된 토큰이면 기존 토큰 삭제 후 새로 등록 (기기 양도)
            deviceTokenRepository.deleteByToken(token)
            log.info("action=device_token_reassigned, oldUserId={}, newUserId={}", existing.userId, userId)
        }

        val deviceToken = DeviceToken.create(userId = userId, token = token, platform = platform)
        val saved = deviceTokenRepository.save(deviceToken)
        log.info("action=device_token_registered, userId={}, platform={}", userId, platform)
        return saved
    }

    /**
     * 디바이스 토큰을 해제한다.
     * 존재하지 않으면 예외 없이 무시한다 (idempotent).
     */
    override fun unregister(
        userId: UUID,
        token: String,
    ) {
        deviceTokenRepository.deleteByUserIdAndToken(userId, token)
        log.info("action=device_token_unregistered, userId={}", userId)
    }
}
