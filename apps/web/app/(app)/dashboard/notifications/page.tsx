'use client'

import { useState, useEffect, useCallback } from 'react'
import type { Notification } from '@aicrafthub/shared'
import { notificationApi } from '@/lib/notification'

export default function NotificationsPage() {
  const [notifications, setNotifications] = useState<Notification[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)

  const fetchNotifications = useCallback(async (p: number) => {
    setIsLoading(true)
    try {
      const data = await notificationApi.getAll(p, 20)
      setNotifications(data.items)
      setTotalPages(data.totalPages)
    } catch {
      // 에러 무시
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchNotifications(page)
  }, [page, fetchNotifications])

  async function handleMarkAsRead(id: string) {
    try {
      await notificationApi.markAsRead(id)
      setNotifications(prev => prev.map(n => n.id === id ? { ...n, readAt: new Date().toISOString() } : n))
    } catch {
      // 에러 무시
    }
  }

  async function handleMarkAllAsRead() {
    try {
      await notificationApi.markAllAsRead()
      const now = new Date().toISOString()
      setNotifications(prev => prev.map(n => ({ ...n, readAt: now })))
    } catch {
      // 에러 무시
    }
  }

  function getTypeLabel(type: string) {
    switch (type) {
      case 'PURCHASE_COMPLETE': return '구매'
      case 'REVIEW_RECEIVED': return '리뷰'
      case 'SETTLEMENT_COMPLETE': return '정산'
      case 'EMAIL_VERIFICATION': return '인증'
      default: return '시스템'
    }
  }

  function getTypeBadgeClass(type: string) {
    switch (type) {
      case 'PURCHASE_COMPLETE': return 'bg-primary/10 text-primary'
      case 'REVIEW_RECEIVED': return 'bg-tertiary/10 text-tertiary'
      case 'SETTLEMENT_COMPLETE': return 'bg-secondary/10 text-secondary'
      default: return 'bg-surface-container text-on-surface-variant'
    }
  }

  return (
    <div className="max-w-3xl mx-auto">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-xl font-bold text-on-surface">알림</h1>
        <button
          onClick={handleMarkAllAsRead}
          className="text-sm text-primary hover:underline"
        >
          모두 읽음
        </button>
      </div>

      {isLoading ? (
        <div className="text-center py-12 text-outline">로딩 중...</div>
      ) : notifications.length === 0 ? (
        <div className="text-center py-12 text-outline">알림이 없습니다</div>
      ) : (
        <div className="space-y-2">
          {notifications.map(notification => (
            <button
              key={notification.id}
              onClick={() => notification.readAt === null && handleMarkAsRead(notification.id)}
              className={`w-full text-left px-4 py-3 rounded-lg transition flex items-start gap-3 ${
                notification.readAt === null
                  ? 'bg-primary/5 hover:bg-primary/10'
                  : 'bg-surface-container-low hover:bg-surface-container'
              }`}
            >
              <span className={`text-[10px] font-semibold px-2 py-0.5 rounded-full mt-1 shrink-0 ${getTypeBadgeClass(notification.type)}`}>
                {getTypeLabel(notification.type)}
              </span>
              <div className="min-w-0 flex-1">
                <p className={`text-sm ${notification.readAt === null ? 'font-semibold text-on-surface' : 'text-on-surface-variant'}`}>
                  {notification.title}
                </p>
                <p className="text-xs text-outline mt-0.5">{notification.message}</p>
                <p className="text-[10px] text-outline mt-1">
                  {new Date(notification.createdAt).toLocaleString('ko-KR')}
                </p>
              </div>
              {notification.readAt === null && (
                <span className="w-2 h-2 bg-primary rounded-full shrink-0 mt-2" />
              )}
            </button>
          ))}
        </div>
      )}

      {/* 페이지네이션 */}
      {totalPages > 1 && (
        <div className="flex justify-center gap-2 mt-6">
          <button
            onClick={() => setPage(p => Math.max(0, p - 1))}
            disabled={page === 0}
            className="px-3 py-1.5 text-sm rounded-lg bg-surface-container text-on-surface-variant disabled:opacity-40 hover:bg-surface-container-high transition"
          >
            이전
          </button>
          <span className="px-3 py-1.5 text-sm text-outline">
            {page + 1} / {totalPages}
          </span>
          <button
            onClick={() => setPage(p => Math.min(totalPages - 1, p + 1))}
            disabled={page >= totalPages - 1}
            className="px-3 py-1.5 text-sm rounded-lg bg-surface-container text-on-surface-variant disabled:opacity-40 hover:bg-surface-container-high transition"
          >
            다음
          </button>
        </div>
      )}
    </div>
  )
}
