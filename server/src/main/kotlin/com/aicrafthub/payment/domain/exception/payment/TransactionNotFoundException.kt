package com.aicrafthub.payment.domain.exception.payment

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.payment.domain.model.shared.PaymentErrorCode

/**
 * 결제 트랜잭션을 찾을 수 없을 때 발생하는 예외.
 */
class TransactionNotFoundException(
    transactionId: String,
) : BusinessException(PaymentErrorCode.TRANSACTION_NOT_FOUND, "결제 트랜잭션을 찾을 수 없습니다: $transactionId")
