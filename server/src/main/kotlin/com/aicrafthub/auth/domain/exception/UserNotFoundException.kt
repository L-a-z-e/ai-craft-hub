package com.aicrafthub.auth.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode

class UserNotFoundException(
    detail: String = "User not found",
) : BusinessException(CommonErrorCode.RESOURCE_NOT_FOUND, detail)
