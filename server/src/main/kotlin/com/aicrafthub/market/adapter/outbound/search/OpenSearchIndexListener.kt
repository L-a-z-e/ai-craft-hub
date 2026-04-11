package com.aicrafthub.market.adapter.outbound.search

import com.aicrafthub.common.domain.event.SkillIndexEvent
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener

/**
 * SkillIndexEvent 수신 → 커밋 후 OpenSearchIndexProcessor에 위임.
 *
 * 리스너 메서드에 @Async + @TransactionalEventListener를 동시에 선언하면
 * Spring 프록시 한계로 @Async가 무시될 수 있으므로, 비동기 실행은 별도 Bean인
 * OpenSearchIndexProcessor에 위임한다.
 */
@Component
@ConditionalOnProperty(name = ["app.opensearch.enabled"], havingValue = "true")
class OpenSearchIndexListener(
    private val processor: OpenSearchIndexProcessor,
) {
    @TransactionalEventListener
    fun handle(event: SkillIndexEvent) {
        processor.processAsync(event)
    }
}
