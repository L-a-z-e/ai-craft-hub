package com.aicrafthub.auth.adapter.outbound.external.oauth2

import com.aicrafthub.auth.application.dto.shared.SocialLoginCommand
import com.aicrafthub.auth.application.port.inbound.oauth.SocialLoginUseCase
import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.common.domain.model.BusinessException
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest
import org.springframework.security.oauth2.core.user.OAuth2User
import org.springframework.stereotype.Component

/**
 * OAuth2 사용자 정보 로드 후 도메인 로직(회원가입/로그인)을 실행한다.
 */
@Component
class CustomOAuth2UserService(
    private val socialLoginUseCase: SocialLoginUseCase,
    private val extractors: List<OAuth2UserInfoExtractor>,
) : DefaultOAuth2UserService() {
    override fun loadUser(userRequest: OAuth2UserRequest): OAuth2User {
        val oauth2User = super.loadUser(userRequest)
        val registrationId = userRequest.clientRegistration.registrationId

        val extractor =
            extractors.find { it.supports(registrationId) }
                ?: throw BusinessException(AuthErrorCode.INVALID_PROVIDER, "지원하지 않는 OAuth2 제공자: $registrationId")

        val userInfo = extractor.extract(oauth2User.attributes)

        val authResult =
            socialLoginUseCase.loginOrRegister(
                SocialLoginCommand(
                    provider = userInfo.provider,
                    providerId = userInfo.providerId,
                    email = userInfo.email,
                    nickname = userInfo.nickname,
                    profileImageUrl = userInfo.profileImageUrl,
                ),
            )

        return OAuth2AuthenticatedUser(
            oauth2User = oauth2User,
            authResult = authResult,
        )
    }
}
