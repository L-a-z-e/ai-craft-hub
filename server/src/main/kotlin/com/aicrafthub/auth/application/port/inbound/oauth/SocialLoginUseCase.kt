package com.aicrafthub.auth.application.port.inbound.oauth

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.SocialLoginCommand

/**
 * 소셜(OAuth2) 로그인 또는 자동 회원가입.
 *
 * 소셜 provider ID로 기존 사용자를 조회하고, 없으면 자동 생성한다.
 * 기존 사용자의 경우 소셜 프로필(닉네임, 프로필 이미지)을 동기화한다.
 *
 * @throws com.aicrafthub.auth.domain.exception.InvalidProviderException 지원하지 않는 provider
 */
interface SocialLoginUseCase {
    fun loginOrRegister(command: SocialLoginCommand): AuthResult
}
