package com.aicrafthub.payment.application.service.payment

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.payment.application.dto.shared.CreatePaymentCommand
import com.aicrafthub.payment.application.dto.shared.TransactionResult
import com.aicrafthub.payment.application.port.inbound.payment.CreatePaymentUseCase
import com.aicrafthub.payment.application.port.outbound.payment.OrderRepository
import com.aicrafthub.payment.application.port.outbound.purchase.PurchaseRepository
import com.aicrafthub.payment.application.port.outbound.SkillInfoPort
import com.aicrafthub.payment.domain.exception.purchase.AlreadyPurchasedException
import com.aicrafthub.payment.domain.exception.purchase.SelfPurchaseNotAllowedException
import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.PaymentErrorCode
import com.aicrafthub.payment.domain.service.PaymentDomainService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 결제 트랜잭션 생성 서비스.
 *
 * 자기 스킬 구매 방지, 중복 구매 방지 검증 후
 * PENDING 상태의 트랜잭션을 생성한다.
 */
@Service
@Transactional
class CreatePaymentService(
    private val orderRepository: OrderRepository,
    private val purchaseRepository: PurchaseRepository,
    private val skillInfoPort: SkillInfoPort,
    private val paymentDomainService: PaymentDomainService,
) : CreatePaymentUseCase {
    override fun create(
        command: CreatePaymentCommand,
        buyerId: UUID,
    ): TransactionResult {
        // 서버사이드 가격 검증 — PUBLISHED 스킬의 가격만 조회됨 (M-4, M-6)
        val actualPrice =
            skillInfoPort.getSkillPrice(command.skillId)
                ?: throw BusinessException(
                    PaymentErrorCode.SKILL_NOT_PURCHASABLE,
                    "결제 불가한 스킬입니다: ${command.skillId}",
                )

        // 클라이언트 전달 금액과 서버 가격 비교 (C-3)
        if (actualPrice.compareTo(command.amount) != 0) {
            throw BusinessException(
                PaymentErrorCode.PRICE_MISMATCH,
                "가격이 일치하지 않습니다: 요청=${command.amount}, 실제=$actualPrice",
            )
        }

        // 스킬 작성자 조회 — 자기 스킬 구매 방지에 사용 (Hexagonal: Service가 outbound port 호출)
        val skillAuthorId =
            skillInfoPort.getSkillAuthorId(command.skillId)
                ?: throw BusinessException(
                    PaymentErrorCode.SKILL_NOT_PURCHASABLE,
                    "스킬 작성자를 조회할 수 없습니다: ${command.skillId}",
                )

        // 자기 스킬 구매 방지
        if (buyerId == skillAuthorId) {
            throw SelfPurchaseNotAllowedException(command.skillId.toString())
        }

        // 중복 구매 방지
        if (purchaseRepository.existsByBuyerIdAndSkillId(buyerId, command.skillId)) {
            throw AlreadyPurchasedException(command.skillId.toString())
        }

        val transaction =
            paymentDomainService.createTransaction(
                buyerId = buyerId,
                skillId = command.skillId,
                amount = Money.of(command.amount),
            )
        val savedTransaction = orderRepository.save(transaction)

        return TransactionResult.from(savedTransaction)
    }
}
