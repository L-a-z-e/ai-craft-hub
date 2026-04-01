package com.aicrafthub.auth.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class UserNotFoundException(
    detail: String = "User not found",
) : BusinessException(ErrorCode.RESOURCE_NOT_FOUND, detail)
