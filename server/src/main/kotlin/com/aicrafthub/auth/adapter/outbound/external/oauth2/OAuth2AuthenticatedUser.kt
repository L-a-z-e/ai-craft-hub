package com.aicrafthub.auth.adapter.outbound.external.oauth2

import com.aicrafthub.auth.application.dto.shared.AuthResult
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.oauth2.core.user.OAuth2User

/**
 * OAuth2 인증 완료 후 AuthResult를 전달하기 위한 래퍼.
 */
class OAuth2AuthenticatedUser(
    private val oauth2User: OAuth2User,
    val authResult: AuthResult,
) : OAuth2User {
    override fun getAttributes(): Map<String, Any> = oauth2User.attributes

    override fun getAuthorities(): Collection<GrantedAuthority> = oauth2User.authorities

    override fun getName(): String =
        authResult.user.id.value
            .toString()
}
