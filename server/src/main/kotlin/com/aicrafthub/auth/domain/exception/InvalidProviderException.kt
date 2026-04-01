package com.aicrafthub.auth.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class InvalidProviderException(
    provider: String,
) : BusinessException(ErrorCode.INVALID_PROVIDER, "유효하지 않은 인증 제공자: $provider")
