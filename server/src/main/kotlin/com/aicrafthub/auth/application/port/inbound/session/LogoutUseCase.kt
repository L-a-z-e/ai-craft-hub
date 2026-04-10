package com.aicrafthub.auth.application.port.inbound.session

import com.aicrafthub.auth.application.dto.shared.LogoutCommand

/**
 * 로그아웃 처리.
 *
 * access token을 블랙리스트에 등록하고, refresh token을 폐기한다.
 * 토큰 만료 시간까지 블랙리스트에 유지된다.
 */
interface LogoutUseCase {
    fun logout(command: LogoutCommand)
}
