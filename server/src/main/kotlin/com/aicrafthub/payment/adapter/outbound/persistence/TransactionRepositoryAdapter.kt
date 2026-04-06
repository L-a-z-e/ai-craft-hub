package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.application.port.outbound.TransactionRepository
import com.aicrafthub.payment.domain.model.OrderId
import com.aicrafthub.payment.domain.model.Transaction
import com.aicrafthub.payment.domain.model.TransactionId
import org.springframework.stereotype.Repository

/**
 * 결제 트랜잭션 저장소 Adapter. TransactionRepository 포트를 구현한다.
 */
@Repository
class TransactionRepositoryAdapter(
    private val jpaRepository: TransactionJpaRepository,
) : TransactionRepository {
    override fun save(transaction: Transaction): Transaction {
        val entity = transaction.toJpaEntity()
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
    }

    override fun findById(id: TransactionId): Transaction? {
        val entity = jpaRepository.findById(id.value).orElse(null) ?: return null
        return entity.toDomain()
    }

    override fun findByOrderId(orderId: OrderId): Transaction? {
        val entity = jpaRepository.findByOrderId(orderId.value) ?: return null
        return entity.toDomain()
    }
}
