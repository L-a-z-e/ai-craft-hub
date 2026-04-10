package com.aicrafthub.craft.application.port.outbound.skill

import java.util.UUID

/**
 * 임베딩 생성/저장 Output Port.
 * ai-service로 임베딩 생성 후 PGVector에 저장한다.
 */
interface EmbeddingPort {
    /** 텍스트 임베딩을 생성한다. */
    fun generateEmbedding(text: String): FloatArray

    /** 스킬에 임베딩을 저장한다. */
    fun storeEmbedding(
        skillId: UUID,
        embedding: FloatArray,
    )
}
