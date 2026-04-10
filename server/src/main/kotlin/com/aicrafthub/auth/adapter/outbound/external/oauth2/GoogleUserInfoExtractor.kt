package com.aicrafthub.auth.adapter.outbound.external.oauth2

import com.aicrafthub.auth.domain.model.shared.Provider
import org.springframework.stereotype.Component

@Component
class GoogleUserInfoExtractor : OAuth2UserInfoExtractor {
    override fun supports(registrationId: String): Boolean = registrationId == "google"

    override fun extract(attributes: Map<String, Any>): OAuth2UserInfo =
        OAuth2UserInfo(
            provider = Provider.GOOGLE,
            providerId =
                attributes["sub"]?.toString()
                    ?: throw IllegalArgumentException("Google OAuth: sub 속성 누락"),
            email = attributes["email"] as? String,
            nickname = attributes["name"] as? String ?: "Google User",
            profileImageUrl = attributes["picture"] as? String,
        )
}
