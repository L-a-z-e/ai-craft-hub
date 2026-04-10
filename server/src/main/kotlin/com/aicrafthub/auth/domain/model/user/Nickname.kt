package com.aicrafthub.auth.domain.model.user

/**
 * 닉네임. 2~20자, 한글/영문/숫자/밑줄만 허용.
 */
@JvmInline
value class Nickname(
    val value: String,
) {
    init {
        require(value.length in MIN_LENGTH..MAX_LENGTH) {
            "닉네임은 ${MIN_LENGTH}~${MAX_LENGTH}자여야 합니다: ${value.length}자"
        }
        require(PATTERN.matches(value)) {
            "닉네임은 한글, 영문, 숫자, 밑줄만 사용할 수 있습니다: $value"
        }
    }

    companion object {
        const val MIN_LENGTH = 2
        const val MAX_LENGTH = 20
        private val PATTERN = Regex("^[가-힣a-zA-Z0-9_]+$")
    }
}
