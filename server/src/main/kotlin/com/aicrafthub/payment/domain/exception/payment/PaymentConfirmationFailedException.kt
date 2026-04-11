package com.aicrafthub.payment.domain.exception.payment

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.payment.domain.model.shared.PaymentErrorCode

/**
 * 결제 승인 처리 중 실패했을 때 발생하는 예외.
 */
class PaymentConfirmationFailedException(
    message: String,
) : BusinessException(PaymentErrorCode.PAYMENT_CONFIRMATION_FAILED, "결제 승인에 실패했습니다: $message")
