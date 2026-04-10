package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.craft.domain.model.shared.CraftErrorCode

class SkillNotFoundException(
    skillId: String,
) : BusinessException(CraftErrorCode.CRAFT_NOT_FOUND, "스킬을 찾을 수 없습니다: $skillId")
