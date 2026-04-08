package com.aicrafthub.common.domain.model

/**
 * 에러 코드 인터페이스. 모듈별 enum이 구현한다.
 *
 * 형식: {모듈_접두사}-{4자리 번호}
 * - CM: Common, AU: Auth, CR: Craft, MK: Market, RV: Review, PM: Payment, NF: Notification, AI: AI, SB: Subscription, CO: Community, LA: Lab
 *
 * [httpStatus]는 domain의 프레임워크 독립성을 위해 Spring HttpStatus 대신 정수로 관리한다.
 */
interface ErrorCode {
    val code: String
    val httpStatus: Int
    val message: String
}
