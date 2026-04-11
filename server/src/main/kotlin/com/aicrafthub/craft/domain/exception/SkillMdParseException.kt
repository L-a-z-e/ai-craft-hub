package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.craft.domain.model.shared.CraftErrorCode

class SkillMdParseException(
    detail: String,
) : BusinessException(CraftErrorCode.SKILL_MD_PARSE_ERROR, detail)
