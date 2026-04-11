package com.aicrafthub.lab.domain.model.shared

import com.aicrafthub.common.domain.model.ErrorCode

enum class LabErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    HARNESS_NOT_FOUND("LA-0001", 404, "Harness not found"),
    HARNESS_PERMISSION_DENIED("LA-0002", 403, "No permission to modify this harness"),
    INVALID_HARNESS_STATE("LA-0003", 409, "Invalid harness state transition"),
    EXPERIMENT_NOT_FOUND("LA-0004", 404, "Experiment not found"),
    EXPERIMENT_PERMISSION_DENIED("LA-0005", 403, "No permission to modify this experiment"),
    INVALID_EXPERIMENT_STATE("LA-0006", 409, "Invalid experiment state transition"),
    EXPERIMENT_VARIANT_LIMIT("LA-0007", 400, "Experiment must have exactly 2 variants"),
    COMPOSITION_ANALYSIS_FAILED("LA-0008", 500, "Composition analysis failed"),
    WATERMARK_FAILED("LA-0009", 500, "Watermark insertion failed"),
    WATERMARK_BUYER_NOT_FOUND("LA-0010", 404, "Watermark buyer could not be identified"),
    HARNESS_SKILL_LIMIT("LA-0011", 400, "Harness cannot exceed 10 skills"),
    DUPLICATE_HARNESS_SKILL("LA-0012", 409, "Skill already in harness"),
    SKILL_NOT_FOUND("LA-0013", 404, "Skill not found"),
    PUBLISH_REQUIREMENT_NOT_MET("LA-0014", 422, "Publish requirements not met"),
}
