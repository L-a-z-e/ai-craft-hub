package com.aicrafthub.lab.domain.model.experiment

/** A/B 테스트 실험 상태 */
enum class ExperimentStatus {
    DRAFT,
    RUNNING,
    COMPLETED,
    CANCELLED,
}
