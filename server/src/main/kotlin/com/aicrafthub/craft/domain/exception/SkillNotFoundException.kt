package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class SkillNotFoundException(
    skillId: String,
) : BusinessException(ErrorCode.CRAFT_NOT_FOUND, "스킬을 찾을 수 없습니다: $skillId")
