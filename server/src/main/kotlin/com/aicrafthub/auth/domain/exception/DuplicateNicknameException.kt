package com.aicrafthub.auth.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class DuplicateNicknameException(
    nickname: String,
) : BusinessException(ErrorCode.DUPLICATE_NICKNAME, "이미 사용 중인 닉네임: $nickname")
