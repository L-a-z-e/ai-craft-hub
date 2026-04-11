package com.aicrafthub.payment.application.service.payment

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.payment.application.dto.shared.RefundCommand
import com.aicrafthub.payment.application.dto.shared.TransactionResult
import com.aicrafthub.payment.application.port.inbound.payment.RefundUseCase
import com.aicrafthub.payment.application.port.outbound.payment.OrderRepository
import com.aicrafthub.payment.application.port.outbound.payment.PGPort
import com.aicrafthub.payment.application.port.outbound.payment.PaymentOrderRepository
import com.aicrafthub.payment.application.port.outbound.purchase.PurchaseRepository
import com.aicrafthub.payment.domain.exception.payment.PaymentConfirmationFailedException
import com.aicrafthub.payment.domain.exception.payment.RefundNotAllowedException
import com.aicrafthub.payment.domain.exception.payment.TransactionNotFoundException
import com.aicrafthub.payment.domain.model.shared.OrderId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 환불 처리 서비스.
 *
 * PG사에 결제 취소 요청 후 트랜잭션을 환불 상태로 변경한다.
 */
@Service
@Transactional
class RefundService(
    private val orderRepository: OrderRepository,
    private val paymentOrderRepository: PaymentOrderRepository,
    private val purchaseRepository: PurchaseRepository,
    private val pgPort: PGPort,
) : RefundUseCase {
    override fun refund(
        command: RefundCommand,
        buyerId: UUID,
    ): TransactionResult {
        // 주문 조회
        val transaction =
            orderRepository.findByOrderId(OrderId(command.orderId))
                ?: throw TransactionNotFoundException(command.orderId)

        // 소유권 검증 — 결제 생성자만 환불 가능
        if (transaction.buyerId != buyerId) {
            throw BusinessException(
                CommonErrorCode.ACCESS_DENIED,
                "환불 권한이 없습니다: orderId=${command.orderId}",
            )
        }

        // 환불 가능 여부 검증
        if (!transaction.canRefund()) {
            throw RefundNotAllowedException(transaction.id.value.toString())
        }

        // 결제 주문 기록에서 paymentKey 조회
        val paymentRecord =
            paymentOrderRepository.findByOrderId(transaction.id)
                ?: throw TransactionNotFoundException(transaction.id.value.toString())

        // PG사 결제 취소 요청
        val cancelResult =
            pgPort.cancelPayment(
                paymentKey = paymentRecord.paymentKey,
                reason = command.reason,
            )

        // PG사 취소 실패 시 예외
        if (!cancelResult.success) {
            throw PaymentConfirmationFailedException(
                cancelResult.failureMessage ?: "PG사 결제 취소 실패",
            )
        }

        // 주문 환불 처리
        val refundedTransaction = transaction.refund()
        orderRepository.save(refundedTransaction)

        // 구매 접근 권한 삭제 (M-5)
        purchaseRepository.deleteByBuyerIdAndSkillId(
            buyerId = transaction.buyerId,
            skillId = transaction.skillId,
        )

        return TransactionResult.from(refundedTransaction)
    }
}
