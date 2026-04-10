package com.aicrafthub.auth.domain.exception

import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.common.domain.model.BusinessException

class DuplicateEmailException(
    email: String,
) : BusinessException(AuthErrorCode.DUPLICATE_EMAIL, "이미 등록된 이메일: $email")
