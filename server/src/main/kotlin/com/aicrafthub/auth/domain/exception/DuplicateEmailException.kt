package com.aicrafthub.auth.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class DuplicateEmailException(
    email: String,
) : BusinessException(ErrorCode.DUPLICATE_EMAIL, "이미 등록된 이메일: $email")
