package com.aicrafthub.review.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class SelfReviewException : BusinessException(ErrorCode.SELF_REVIEW_NOT_ALLOWED, "본인의 스킬에는 리뷰를 작성할 수 없습니다")
