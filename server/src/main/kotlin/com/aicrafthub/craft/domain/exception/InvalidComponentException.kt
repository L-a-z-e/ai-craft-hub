package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class InvalidComponentException(
    detail: String,
) : BusinessException(ErrorCode.INVALID_COMPONENT, detail)
