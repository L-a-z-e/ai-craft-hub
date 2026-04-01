package com.aicrafthub.common.domain.model

/**
 * 비즈니스 규칙 위반 시 사용하는 기본 예외.
 * [ErrorCode]와 매핑되어 일관된 API 에러 응답을 생성한다.
 */
open class BusinessException(
    val errorCode: ErrorCode,
    override val message: String = errorCode.message,
    override val cause: Throwable? = null,
) : RuntimeException(message, cause)
