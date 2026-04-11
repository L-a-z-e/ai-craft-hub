package com.aicrafthub.payment.application.port.inbound.payment

import com.aicrafthub.payment.application.dto.shared.ConfirmPaymentCommand
import com.aicrafthub.payment.application.dto.shared.TransactionResult
import java.util.UUID

/**
 * PG사 결제 승인을 처리한다.
 *
 * PG사에 승인 요청 후 트랜잭션 확정, 결제 기록 생성,
 * 구매 내역 생성, 정산 기록 생성을 수행한다.
 */
interface ConfirmPaymentUseCase {
    fun confirm(
        command: ConfirmPaymentCommand,
        buyerId: UUID,
    ): TransactionResult
}
