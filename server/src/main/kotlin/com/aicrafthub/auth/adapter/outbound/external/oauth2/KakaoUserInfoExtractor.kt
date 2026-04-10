package com.aicrafthub.auth.adapter.outbound.external.oauth2

import com.aicrafthub.auth.domain.model.shared.Provider
import org.springframework.stereotype.Component

@Component
class KakaoUserInfoExtractor : OAuth2UserInfoExtractor {
    override fun supports(registrationId: String): Boolean = registrationId == "kakao"

    @Suppress("UNCHECKED_CAST")
    override fun extract(attributes: Map<String, Any>): OAuth2UserInfo {
        val kakaoAccount = attributes["kakao_account"] as? Map<String, Any> ?: emptyMap()
        val profile = kakaoAccount["profile"] as? Map<String, Any> ?: emptyMap()

        return OAuth2UserInfo(
            provider = Provider.KAKAO,
            providerId = attributes["id"].toString(),
            email = kakaoAccount["email"] as? String,
            nickname = profile["nickname"] as? String ?: "Kakao User",
            profileImageUrl = profile["profile_image_url"] as? String,
        )
    }
}
