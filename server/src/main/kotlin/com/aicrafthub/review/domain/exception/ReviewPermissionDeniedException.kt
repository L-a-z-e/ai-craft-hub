package com.aicrafthub.review.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.review.domain.model.shared.ReviewErrorCode
import java.util.UUID

class ReviewPermissionDeniedException(
    reviewId: UUID,
) : BusinessException(ReviewErrorCode.REVIEW_PERMISSION_DENIED, "리뷰 수정 권한 없음: $reviewId")
