package com.aicrafthub.payment.domain.exception.payment

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.payment.domain.model.shared.PaymentErrorCode

/**
 * 이미 승인된 결제를 다시 승인하려 할 때 발생하는 예외.
 */
class PaymentAlreadyConfirmedException(
    transactionId: String,
) : BusinessException(PaymentErrorCode.PAYMENT_ALREADY_CONFIRMED, "이미 승인된 결제입니다: $transactionId")
