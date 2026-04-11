package com.aicrafthub.lab.domain.model.harness

import java.util.UUID

/** Harness에 포함된 스킬 바인딩 (value object) */
data class HarnessSkillBinding(
    val skillId: UUID,
    val orderIndex: Int,
    val configuration: Map<String, Any> = emptyMap(),
)
