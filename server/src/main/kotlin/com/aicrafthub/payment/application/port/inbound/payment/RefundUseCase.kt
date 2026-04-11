package com.aicrafthub.payment.application.port.inbound.payment

import com.aicrafthub.payment.application.dto.shared.RefundCommand
import com.aicrafthub.payment.application.dto.shared.TransactionResult
import java.util.UUID

/**
 * 결제를 환불한다.
 *
 * PG사에 취소 요청 후 트랜잭션을 환불 상태로 변경한다.
 */
interface RefundUseCase {
    fun refund(
        command: RefundCommand,
        buyerId: UUID,
    ): TransactionResult
}
