package com.aicrafthub.review.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode
import java.util.UUID

class ReviewPermissionDeniedException(
    reviewId: UUID,
) : BusinessException(ErrorCode.REVIEW_PERMISSION_DENIED, "리뷰 수정 권한 없음: $reviewId")
