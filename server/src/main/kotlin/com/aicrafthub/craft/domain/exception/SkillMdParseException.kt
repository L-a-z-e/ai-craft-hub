package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class SkillMdParseException(
    detail: String,
) : BusinessException(ErrorCode.SKILL_MD_PARSE_ERROR, detail)
