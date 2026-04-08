package com.aicrafthub.common.adapter.config

import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource
import org.springframework.transaction.support.TransactionSynchronizationManager

/**
 * @Transactional(readOnly = true) 트랜잭션을 Read Replica로 라우팅한다.
 *
 * TransactionSynchronizationManager.isCurrentTransactionReadOnly() 가 true이면
 * DataSourceType.REPLICA, 그 외에는 DataSourceType.PRIMARY를 반환한다.
 */
class ReadReplicaRoutingDataSource : AbstractRoutingDataSource() {
    override fun determineCurrentLookupKey(): Any =
        if (TransactionSynchronizationManager.isCurrentTransactionReadOnly()) {
            DataSourceType.REPLICA
        } else {
            DataSourceType.PRIMARY
        }
}

enum class DataSourceType {
    PRIMARY,
    REPLICA,
}
