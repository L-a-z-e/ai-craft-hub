package com.aicrafthub.payment.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

/**
 * 본인이 만든 스킬을 본인이 구매하려 할 때 발생하는 예외.
 */
class SelfPurchaseNotAllowedException(
    skillId: String,
) : BusinessException(ErrorCode.SELF_PURCHASE_NOT_ALLOWED, "본인의 스킬은 구매할 수 없습니다: $skillId")
