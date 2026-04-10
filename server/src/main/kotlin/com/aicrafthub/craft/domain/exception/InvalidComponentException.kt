package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.craft.domain.model.shared.CraftErrorCode

class InvalidComponentException(
    detail: String,
) : BusinessException(CraftErrorCode.INVALID_COMPONENT, detail)
