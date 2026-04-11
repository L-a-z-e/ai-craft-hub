package com.aicrafthub.payment.domain.exception.purchase

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.payment.domain.model.shared.PaymentErrorCode

/**
 * 이미 구매한 스킬을 다시 구매하려 할 때 발생하는 예외.
 */
class AlreadyPurchasedException(
    skillId: String,
) : BusinessException(PaymentErrorCode.ALREADY_PURCHASED, "이미 구매한 스킬입니다: $skillId")
