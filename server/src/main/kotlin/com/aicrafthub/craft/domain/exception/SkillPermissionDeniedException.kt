package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.craft.domain.model.shared.CraftErrorCode

class SkillPermissionDeniedException(
    skillId: String,
) : BusinessException(CraftErrorCode.SKILL_PERMISSION_DENIED, "스킬 수정 권한 없음: $skillId")
