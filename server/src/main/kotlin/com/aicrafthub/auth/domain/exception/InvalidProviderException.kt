package com.aicrafthub.auth.domain.exception

import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.common.domain.model.BusinessException

class InvalidProviderException(
    provider: String,
) : BusinessException(AuthErrorCode.INVALID_PROVIDER, "유효하지 않은 인증 제공자: $provider")
