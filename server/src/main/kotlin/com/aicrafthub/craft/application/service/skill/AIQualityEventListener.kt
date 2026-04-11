package com.aicrafthub.craft.application.service.skill

import com.aicrafthub.craft.domain.event.SkillPublishedEvent
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener

/**
 * 스킬 게시 이벤트 리스너.
 * 트랜잭션 커밋 후 비동기 프로세서에 위임한다.
 * @Async와 @TransactionalEventListener를 분리하여 ThreadLocal 미전파 문제를 방지한다.
 */
@Component
class AIQualityEventListener(
    private val aiQualityAsyncProcessor: AIQualityAsyncProcessor,
) {
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun handleSkillPublished(event: SkillPublishedEvent) {
        aiQualityAsyncProcessor.processAsync(event)
    }
}
