package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.craft.domain.model.shared.CraftErrorCode

class PublishRequirementException(
    missingRequirements: List<String>,
) : BusinessException(
        CraftErrorCode.PUBLISH_REQUIREMENT_NOT_MET,
        "게시 요구사항 미충족: ${missingRequirements.joinToString(", ")}",
    )
