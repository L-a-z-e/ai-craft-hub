package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class PublishRequirementException(
    missingRequirements: List<String>,
) : BusinessException(
        ErrorCode.PUBLISH_REQUIREMENT_NOT_MET,
        "게시 요구사항 미충족: ${missingRequirements.joinToString(", ")}",
    )
