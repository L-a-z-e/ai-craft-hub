package com.aicrafthub.review.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode
import java.util.UUID

class DuplicateReviewException(
    skillId: UUID,
) : BusinessException(ErrorCode.DUPLICATE_REVIEW, "이미 이 스킬에 리뷰를 작성했습니다: $skillId")
