package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.craft.domain.model.shared.CraftErrorCode

class VersionConflictException(
    version: String,
) : BusinessException(CraftErrorCode.VERSION_CONFLICT, "이미 존재하는 버전: $version")
