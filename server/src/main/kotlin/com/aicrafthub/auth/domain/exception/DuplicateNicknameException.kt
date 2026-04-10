package com.aicrafthub.auth.domain.exception

import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.common.domain.model.BusinessException

class DuplicateNicknameException(
    nickname: String,
) : BusinessException(AuthErrorCode.DUPLICATE_NICKNAME, "이미 사용 중인 닉네임: $nickname")
