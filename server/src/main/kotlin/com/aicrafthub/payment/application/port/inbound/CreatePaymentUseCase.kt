package com.aicrafthub.payment.application.port.inbound

import com.aicrafthub.payment.application.dto.CreatePaymentCommand
import com.aicrafthub.payment.application.dto.TransactionResult
import java.util.UUID

/**
 * 결제 트랜잭션을 생성한다.
 *
 * 자기 스킬 구매 방지, 중복 구매 방지 검증 후
 * PENDING 상태의 트랜잭션을 만든다.
 */
interface CreatePaymentUseCase {
    fun create(
        command: CreatePaymentCommand,
        buyerId: UUID,
    ): TransactionResult
}
