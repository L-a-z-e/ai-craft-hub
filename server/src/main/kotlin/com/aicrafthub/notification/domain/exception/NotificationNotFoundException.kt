package com.aicrafthub.notification.domain.exception

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.ErrorCode
import java.util.UUID

/**
 * 알림을 찾을 수 없을 때 발생하는 예외.
 */
class NotificationNotFoundException(
    notificationId: UUID,
) : BusinessException(
        errorCode = ErrorCode.NOTIFICATION_NOT_FOUND,
        message = "알림을 찾을 수 없습니다: $notificationId",
    )
