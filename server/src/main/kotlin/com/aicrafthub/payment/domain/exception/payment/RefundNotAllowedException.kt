package com.aicrafthub.payment.domain.exception.payment

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.payment.domain.model.shared.PaymentErrorCode

/**
 * 환불이 허용되지 않는 상태에서 환불을 시도할 때 발생하는 예외.
 */
class RefundNotAllowedException(
    transactionId: String,
) : BusinessException(PaymentErrorCode.REFUND_NOT_ALLOWED, "환불할 수 없는 결제입니다: $transactionId")
