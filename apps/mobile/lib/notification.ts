import { api } from './api'
import type { Notification, PageResponse, UnreadCountResponse } from '@aicrafthub/shared'

export const notificationApi = {
  list: (page = 0, size = 20) =>
    api.get<PageResponse<Notification>>(
      `/api/v1/notifications?page=${page}&size=${size}`,
    ),
  unreadCount: () =>
    api.get<UnreadCountResponse>('/api/v1/notifications/unread-count'),
  markAsRead: (id: string) =>
    api.patch<void>(`/api/v1/notifications/${id}/read`),
  markAllAsRead: () =>
    api.patch<void>('/api/v1/notifications/read-all'),
}
