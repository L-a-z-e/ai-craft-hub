package com.aicrafthub.craft.domain.model.shared

import com.aicrafthub.common.domain.model.ErrorCode

enum class CraftErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    CRAFT_NOT_FOUND("CR-0001", 404, "Craft not found"),
    CRAFT_ALREADY_EXISTS("CR-0002", 409, "Craft already exists"),
    INVALID_SKILL_STATE("CR-0003", 409, "Invalid skill state transition"),
    VERSION_CONFLICT("CR-0004", 409, "Version conflict"),
    INVALID_COMPONENT("CR-0005", 400, "Invalid skill component"),
    SKILL_MD_PARSE_ERROR("CR-0006", 400, "Failed to parse SKILL.md"),
    FILE_UPLOAD_ERROR("CR-0007", 500, "File upload failed"),
    FILE_SIZE_EXCEEDED("CR-0008", 400, "File size exceeded"),
    FILE_TYPE_NOT_ALLOWED("CR-0009", 400, "File type not allowed"),
    PUBLISH_REQUIREMENT_NOT_MET("CR-0010", 422, "Publish requirements not met"),
    SKILL_ALREADY_PUBLISHED("CR-0011", 409, "Skill is already published"),
    SKILL_PERMISSION_DENIED("CR-0012", 403, "No permission to modify this skill"),
}
