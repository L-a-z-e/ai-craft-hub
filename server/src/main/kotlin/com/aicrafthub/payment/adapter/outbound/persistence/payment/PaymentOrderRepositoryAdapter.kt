package com.aicrafthub.payment.adapter.outbound.persistence.payment

import com.aicrafthub.payment.application.port.outbound.payment.PaymentOrderRepository
import com.aicrafthub.payment.domain.model.payment.PaymentRecord
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * PG사 결제 주문 기록 저장소 Adapter. PaymentOrderRepository 포트를 구현한다.
 */
@Repository
class PaymentOrderRepositoryAdapter(
    private val jpaRepository: PaymentOrderJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val paymentOrderMapper: PaymentOrderMapper,
) : PaymentOrderRepository {
    override fun save(paymentRecord: PaymentRecord): PaymentRecord {
        val orderInternalId = resolveOrderInternalId(paymentRecord.orderId) ?: 0L
        val entity = with(paymentOrderMapper) { paymentRecord.toJpaEntity(orderInternalId) }
        val saved = jpaRepository.save(entity)
        val orderPublicId = resolveOrderPublicId(saved.orderId) ?: paymentRecord.orderId.value
        return with(paymentOrderMapper) { saved.toDomain(orderPublicId) }
    }

    override fun findByOrderId(orderId: TransactionId): PaymentRecord? {
        val internalOrderId = resolveOrderInternalId(orderId) ?: return null
        val entity = jpaRepository.findByOrderId(internalOrderId) ?: return null
        return with(paymentOrderMapper) { entity.toDomain(orderId.value) }
    }

    /** orders.public_id(UUID) → orders.id(Long) 조회 */
    private fun resolveOrderInternalId(orderId: TransactionId): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM orders WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                orderId.value,
            ).firstOrNull()

    /** orders.id(Long) → orders.public_id(UUID) 조회 */
    private fun resolveOrderPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM orders WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()
}
