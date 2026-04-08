export type NotificationType =
  | 'PURCHASE_COMPLETE'
  | 'REVIEW_RECEIVED'
  | 'SETTLEMENT_COMPLETE'
  | 'EMAIL_VERIFICATION'
  | 'SUBSCRIPTION_ACTIVATED'
  | 'SYSTEM'

export type DevicePlatform = 'IOS' | 'ANDROID'

export interface RegisterDeviceTokenRequest {
  token: string
  platform: DevicePlatform
}

export interface Notification {
  id: string
  type: NotificationType
  title: string
  message: string
  referenceId: string | null
  referenceType: string | null
  /** null이면 미읽음, ISO timestamp이면 읽음 */
  readAt: string | null
  createdAt: string
}

/** @deprecated PageResponse<Notification>을 사용하세요. */
export interface NotificationPage {
  items: Notification[]
  page: number
  size: number
  totalElements: number
  totalPages: number
}

export interface UnreadCountResponse {
  count: number
}
