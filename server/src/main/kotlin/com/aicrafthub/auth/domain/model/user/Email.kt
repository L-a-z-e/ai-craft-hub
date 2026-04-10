package com.aicrafthub.auth.domain.model.user

/**
 * 이메일 주소. 생성 시 형식 검증 및 정규화(소문자, 공백 제거)를 수행한다.
 */
@JvmInline
value class Email(
    val value: String,
) {
    init {
        require(PATTERN.matches(value)) { "유효하지 않은 이메일 형식: $value" }
    }

    companion object {
        private val PATTERN =
            Regex(
                "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$",
            )

        fun of(raw: String): Email = Email(raw.trim().lowercase())

        fun noEmail(
            provider: String,
            providerId: String?,
        ): Email = Email("${provider.lowercase()}-${providerId ?: "unknown"}@noemail.aicrafthub.com")
    }
}
