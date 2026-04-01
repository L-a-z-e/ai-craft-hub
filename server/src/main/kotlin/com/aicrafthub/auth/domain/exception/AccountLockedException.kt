package com.aicrafthub.auth.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode
import java.time.Instant

class AccountLockedException(
    lockedUntil: Instant,
) : BusinessException(ErrorCode.ACCOUNT_LOCKED, "계정이 $lockedUntil 까지 잠겨 있습니다")
