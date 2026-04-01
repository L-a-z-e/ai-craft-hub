package com.aicrafthub.auth.adapter.outbound.oauth2

import com.aicrafthub.auth.domain.model.Provider
import org.springframework.stereotype.Component

@Component
class GoogleUserInfoExtractor : OAuth2UserInfoExtractor {
    override fun supports(registrationId: String): Boolean = registrationId == "google"

    override fun extract(attributes: Map<String, Any>): OAuth2UserInfo =
        OAuth2UserInfo(
            provider = Provider.GOOGLE,
            providerId = attributes["sub"] as String,
            email = attributes["email"] as? String,
            nickname = attributes["name"] as? String ?: "Google User",
            profileImageUrl = attributes["picture"] as? String,
        )
}
