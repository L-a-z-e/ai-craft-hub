package com.aicrafthub.auth.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class InvalidPasswordException : BusinessException(ErrorCode.INVALID_CREDENTIALS)
