package com.aicrafthub.auth.adapter.outbound.external.oauth2

import com.aicrafthub.auth.domain.model.shared.Provider

/**
 * OAuth2 제공자별 사용자 정보 추출 결과.
 */
data class OAuth2UserInfo(
    val provider: Provider,
    val providerId: String,
    val email: String?,
    val nickname: String,
    val profileImageUrl: String? = null,
)

/**
 * OAuth2 제공자별 사용자 정보 추출 인터페이스.
 */
interface OAuth2UserInfoExtractor {
    fun supports(registrationId: String): Boolean

    fun extract(attributes: Map<String, Any>): OAuth2UserInfo
}
