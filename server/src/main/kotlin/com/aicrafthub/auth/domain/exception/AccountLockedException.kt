package com.aicrafthub.auth.domain.exception

import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.common.domain.model.BusinessException
import java.time.Instant

class AccountLockedException(
    lockedUntil: Instant,
) : BusinessException(AuthErrorCode.ACCOUNT_LOCKED, "계정이 $lockedUntil 까지 잠겨 있습니다")
