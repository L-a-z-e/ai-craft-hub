import type { Notification, PageResponse, UnreadCountResponse } from '@aicrafthub/shared'
import { api } from './api'

export const notificationApi = {
  getAll: (page = 0, size = 20) =>
    api.get<PageResponse<Notification>>(`/api/v1/notifications?page=${page}&size=${size}`),

  getUnreadCount: () =>
    api.get<UnreadCountResponse>('/api/v1/notifications/unread-count'),

  markAsRead: (id: string) =>
    api.patch<void>(`/api/v1/notifications/${id}/read`),

  markAllAsRead: () =>
    api.patch<void>('/api/v1/notifications/read-all'),
}

export const emailApi = {
  requestVerification: () =>
    api.post<void>('/api/v1/email/verify/request'),
}
