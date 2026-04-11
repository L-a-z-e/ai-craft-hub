package com.aicrafthub.payment.application.service.payment

import com.aicrafthub.common.domain.event.PaymentConfirmedEvent
import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.payment.application.dto.shared.ConfirmPaymentCommand
import com.aicrafthub.payment.application.dto.shared.TransactionResult
import com.aicrafthub.payment.application.port.inbound.payment.ConfirmPaymentUseCase
import com.aicrafthub.payment.application.port.outbound.SkillInfoPort
import com.aicrafthub.payment.application.port.outbound.payment.OrderRepository
import com.aicrafthub.payment.application.port.outbound.payment.PGPort
import com.aicrafthub.payment.application.port.outbound.payment.PaymentOrderRepository
import com.aicrafthub.payment.application.port.outbound.purchase.PurchaseRepository
import com.aicrafthub.payment.application.port.outbound.settlement.SettlementRepository
import com.aicrafthub.payment.domain.exception.payment.PaymentAlreadyConfirmedException
import com.aicrafthub.payment.domain.exception.payment.PaymentConfirmationFailedException
import com.aicrafthub.payment.domain.exception.payment.TransactionNotFoundException
import com.aicrafthub.payment.domain.model.payment.PaymentRecord
import com.aicrafthub.payment.domain.model.purchase.Purchase
import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.OrderId
import com.aicrafthub.payment.domain.service.PaymentDomainService
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * PG사 결제 승인 처리 서비스.
 *
 * PG사에 승인 요청 후, 트랜잭션 확정 -> 결제 기록 생성 ->
 * 구매 내역 생성 -> 정산 기록 생성 -> 이벤트 발행을 수행한다.
 */
@Service
@Transactional
class ConfirmPaymentService(
    private val orderRepository: OrderRepository,
    private val paymentOrderRepository: PaymentOrderRepository,
    private val purchaseRepository: PurchaseRepository,
    private val settlementRepository: SettlementRepository,
    private val pgPort: PGPort,
    private val skillInfoPort: SkillInfoPort,
    private val paymentDomainService: PaymentDomainService,
    private val eventPublisher: ApplicationEventPublisher,
) : ConfirmPaymentUseCase {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun confirm(
        command: ConfirmPaymentCommand,
        buyerId: UUID,
    ): TransactionResult {
        // 주문 조회
        val transaction =
            orderRepository.findByOrderId(OrderId(command.orderId))
                ?: throw TransactionNotFoundException(command.orderId)

        // 소유권 검증 — 결제 생성자만 승인 가능
        if (transaction.buyerId != buyerId) {
            throw BusinessException(
                CommonErrorCode.ACCESS_DENIED,
                "결제 승인 권한이 없습니다: orderId=${command.orderId}",
            )
        }

        // 이미 승인된 결제 체크 (M-3)
        if (!transaction.canConfirm()) {
            throw PaymentAlreadyConfirmedException(command.orderId)
        }

        // 금액 검증
        if (transaction.amount != Money.of(command.amount)) {
            throw PaymentConfirmationFailedException(
                "결제 금액이 일치하지 않습니다: orderId=${command.orderId}",
            )
        }

        // PG사 결제 승인 요청
        val pgResult =
            pgPort.confirmPayment(
                paymentKey = command.paymentKey,
                orderId = command.orderId,
                amount = command.amount,
            )

        // PG사 승인 실패 시 주문 실패 처리 (최선 노력 — DB 저장 실패해도 예외 유지)
        if (!pgResult.success) {
            runCatching {
                val failedTransaction = transaction.fail()
                orderRepository.save(failedTransaction)
            }.onFailure { e ->
                log.warn(
                    "action=fail_order_save_failed, orderId={}, error={}",
                    command.orderId,
                    e.message,
                )
            }
            throw PaymentConfirmationFailedException(
                pgResult.failureMessage ?: "PG사 결제 승인 실패",
            )
        }

        // PG 승인 후 DB 저장 — 실패 시 PG 취소 (보상 트랜잭션)
        try {
            // 주문 승인 확정
            val confirmedTransaction = transaction.confirm()
            orderRepository.save(confirmedTransaction)

            // 결제 주문 기록 생성
            val paymentRecord =
                PaymentRecord.create(
                    orderId = confirmedTransaction.id,
                    paymentKey = command.paymentKey,
                    method = pgResult.method,
                    rawResponse = pgResult.rawResponse,
                )
            paymentOrderRepository.save(paymentRecord)

            // 구매 내역 생성
            val purchase =
                Purchase.create(
                    buyerId = confirmedTransaction.buyerId,
                    skillId = confirmedTransaction.skillId,
                    orderId = confirmedTransaction.id,
                )
            purchaseRepository.save(purchase)

            // 정산 기록 생성
            val sellerId = skillInfoPort.getSkillAuthorId(confirmedTransaction.skillId)
            if (sellerId == null) {
                log.warn(
                    "action=settlement_skipped, orderId={}, reason=seller_not_found",
                    confirmedTransaction.id.value,
                )
            }
            if (sellerId != null) {
                val settlement =
                    paymentDomainService.createSettlement(
                        sellerId = sellerId,
                        orderId = confirmedTransaction.id,
                        sellAmount = confirmedTransaction.amount,
                    )
                settlementRepository.save(settlement)
            }

            // 결제 승인 이벤트 발행
            val skillTitle = skillInfoPort.getSkillTitle(confirmedTransaction.skillId) ?: "Unknown"
            eventPublisher.publishEvent(
                PaymentConfirmedEvent(
                    transactionId = confirmedTransaction.id.value,
                    buyerId = confirmedTransaction.buyerId,
                    sellerId = sellerId,
                    skillId = confirmedTransaction.skillId,
                    skillTitle = skillTitle,
                    amount = confirmedTransaction.amount.value,
                ),
            )

            return TransactionResult.from(confirmedTransaction)
        } catch (e: Exception) {
            // PG 승인은 성공했지만 DB 저장 실패 → PG 취소로 보상
            log.error(
                "action=compensatePayment, orderId={}, paymentKey={}, error={}",
                command.orderId,
                command.paymentKey,
                e.message,
            )
            try {
                pgPort.cancelPayment(command.paymentKey, "DB 저장 실패로 인한 자동 취소")
            } catch (cancelError: Exception) {
                log.error(
                    "action=compensatePaymentFailed, orderId={}, paymentKey={}, error={}",
                    command.orderId,
                    command.paymentKey,
                    cancelError.message,
                )
            }
            throw e
        }
    }
}
