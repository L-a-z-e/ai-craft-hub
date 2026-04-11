package com.aicrafthub.community.domain.model.shared

import com.aicrafthub.common.domain.model.ErrorCode

enum class CommunityErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    ALREADY_FOLLOWING("CO-0001", 409, "Already following this user"),
    NOT_FOLLOWING("CO-0002", 404, "Not following this user"),
    SELF_FOLLOW_NOT_ALLOWED("CO-0003", 403, "Cannot follow yourself"),
    DISCUSSION_NOT_FOUND("CO-0004", 404, "Discussion not found"),
    DISCUSSION_PERMISSION_DENIED("CO-0005", 403, "No permission to modify this discussion"),
    ANSWER_ALREADY_ACCEPTED("CO-0006", 409, "Answer already accepted"),
    ONLY_SKILL_AUTHOR_CAN_ACCEPT("CO-0007", 403, "Only skill author can accept answers"),
    USER_NOT_FOUND("CO-0008", 404, "User not found"),
    SKILL_NOT_PUBLISHED("CO-0009", 404, "Skill is not published"),
    ANSWER_NOT_ACCEPTED("CO-0010", 409, "Answer is not accepted yet"),
    TARGET_IS_NOT_ANSWER("CO-0011", 400, "Target discussion is not an answer"),
}
