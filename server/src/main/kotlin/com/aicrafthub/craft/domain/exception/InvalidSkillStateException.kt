package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode
import com.aicrafthub.craft.domain.model.SkillStatus

class InvalidSkillStateException(
    current: SkillStatus,
    target: SkillStatus,
) : BusinessException(ErrorCode.INVALID_SKILL_STATE, "상태 전이 불가: $current → $target")
