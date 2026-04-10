package com.aicrafthub.auth.domain.model.user

/**
 * 해시 전 원시 비밀번호. 생성 시 정책을 검증한다.
 * 최소 8자, 영문 1자 이상, 숫자 1자 이상, 특수문자 1자 이상.
 * 이 객체는 절대 영속화하지 않는다.
 */
@JvmInline
value class Password(
    val value: String,
) {
    init {
        require(value.length >= MIN_LENGTH) {
            "비밀번호는 최소 ${MIN_LENGTH}자 이상이어야 합니다"
        }
        require(value.length <= MAX_LENGTH) {
            "비밀번호는 최대 ${MAX_LENGTH}자 이하여야 합니다"
        }
        require(HAS_LETTER.containsMatchIn(value)) {
            "비밀번호에 영문자가 1자 이상 포함되어야 합니다"
        }
        require(HAS_DIGIT.containsMatchIn(value)) {
            "비밀번호에 숫자가 1자 이상 포함되어야 합니다"
        }
        require(HAS_SPECIAL.containsMatchIn(value)) {
            "비밀번호에 특수문자가 1자 이상 포함되어야 합니다"
        }
    }

    companion object {
        const val MIN_LENGTH = 8
        const val MAX_LENGTH = 100
        private val HAS_LETTER = Regex("[a-zA-Z]")
        private val HAS_DIGIT = Regex("[0-9]")
        private val HAS_SPECIAL = Regex("[^a-zA-Z0-9]")
    }
}
