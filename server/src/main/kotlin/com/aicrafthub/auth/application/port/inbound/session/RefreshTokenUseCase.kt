package com.aicrafthub.auth.application.port.inbound.session

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.RefreshCommand

/**
 * JWT 토큰 갱신.
 *
 * refresh token을 검증하고 새 access/refresh 토큰 쌍을 발급한다.
 * token rotation: 기존 refresh token은 무효화하고 새 토큰을 발급한다.
 *
 * @throws com.aicrafthub.common.domain.model.BusinessException 유효하지 않거나 만료된 토큰
 */
interface RefreshTokenUseCase {
    fun refresh(command: RefreshCommand): AuthResult
}
