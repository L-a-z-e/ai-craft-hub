package com.aicrafthub.payment.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

/**
 * 결제 트랜잭션을 찾을 수 없을 때 발생하는 예외.
 */
class TransactionNotFoundException(
    transactionId: String,
) : BusinessException(ErrorCode.TRANSACTION_NOT_FOUND, "결제 트랜잭션을 찾을 수 없습니다: $transactionId")
