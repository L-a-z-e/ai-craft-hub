package com.aicrafthub.craft.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode

class VersionConflictException(
    version: String,
) : BusinessException(ErrorCode.VERSION_CONFLICT, "이미 존재하는 버전: $version")
