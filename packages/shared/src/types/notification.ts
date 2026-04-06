export type NotificationType =
  | 'PURCHASE_COMPLETE'
  | 'REVIEW_RECEIVED'
  | 'SETTLEMENT_COMPLETE'
  | 'EMAIL_VERIFICATION'
  | 'SYSTEM'

export interface Notification {
  id: string
  type: NotificationType
  title: string
  message: string
  referenceId: string | null
  referenceType: string | null
  isRead: boolean
  createdAt: string
}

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
