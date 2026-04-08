package com.aicrafthub.auth.domain.exception

import com.aicrafthub.auth.domain.model.AuthErrorCode
import com.aicrafthub.common.domain.model.BusinessException

class InvalidPasswordException : BusinessException(AuthErrorCode.INVALID_CREDENTIALS)
