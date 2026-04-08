'use client'

import { useEffect, useRef, useState, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import type { Notification } from '@aicrafthub/shared'
import { notificationApi } from '@/lib/notification'

function formatTime(createdAt: string) {
  const diff = Date.now() - new Date(createdAt).getTime()
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return '방금'
  if (minutes < 60) return `${minutes}분 전`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}시간 전`
  const days = Math.floor(hours / 24)
  return `${days}일 전`
}

interface NotificationPanelProps {
  isOpen: boolean
  onClose: () => void
  realtimeNotifications: Notification[]
  onMarkAsRead: (id: string) => void
  onMarkAllAsRead: () => void
}

export function NotificationPanel({
  isOpen,
  onClose,
  realtimeNotifications,
  onMarkAsRead,
  onMarkAllAsRead,
}: NotificationPanelProps) {
  const router = useRouter()
  const panelRef = useRef<HTMLDivElement>(null)
  const [dbNotifications, setDbNotifications] = useState<Notification[]>([])
  const [isLoaded, setIsLoaded] = useState(false)

  // 패널 열릴 때 DB에서 알림 로드
  useEffect(() => {
    if (!isOpen) return
    let cancelled = false
    notificationApi.getAll(0, 10)
      .then(data => { if (!cancelled) { setDbNotifications(data.items); setIsLoaded(true) } })
      .catch(() => {})
    return () => { cancelled = true }
  }, [isOpen])

  // 외부 클릭 시 닫기
  useEffect(() => {
    if (!isOpen) return
    function handleClickOutside(e: MouseEvent) {
      if (panelRef.current && !panelRef.current.contains(e.target as Node)) {
        onClose()
      }
    }
    document.addEventListener('mousedown', handleClickOutside)
    return () => document.removeEventListener('mousedown', handleClickOutside)
  }, [isOpen, onClose])

  // 실시간 알림 + DB 알림 합치기 (중복 제거)
  const allNotifications = useCallback(() => {
    const realtimeIds = new Set(realtimeNotifications.map(n => n.id))
    const filtered = dbNotifications.filter(n => !realtimeIds.has(n.id))
    return [...realtimeNotifications, ...filtered].slice(0, 15)
  }, [realtimeNotifications, dbNotifications])

  if (!isOpen) return null

  const notifications = allNotifications()

  function getTypeIcon(type: string) {
    switch (type) {
      case 'PURCHASE_COMPLETE': return '💰'
      case 'REVIEW_RECEIVED': return '⭐'
      case 'SETTLEMENT_COMPLETE': return '💵'
      case 'EMAIL_VERIFICATION': return '✉️'
      default: return '🔔'
    }
  }

  function handleClick(notification: Notification) {
    if (notification.readAt === null) {
      onMarkAsRead(notification.id)
    }
    onClose()
    if (notification.referenceType === 'TRANSACTION') {
      router.push('/dashboard/purchases')
    } else if (notification.referenceType === 'REVIEW') {
      router.push('/dashboard/skills')
    }
  }

  return (
    <div
      ref={panelRef}
      className="absolute right-0 top-full mt-1 w-80 bg-surface-container-highest rounded-xl shadow-xl shadow-black/30 backdrop-blur-xl z-50 overflow-hidden"
    >
      {/* 헤더 */}
      <div className="flex items-center justify-between px-4 py-3 border-b border-outline-variant/15">
        <span className="text-sm font-semibold text-on-surface">알림</span>
        <button
          onClick={onMarkAllAsRead}
          className="text-xs text-primary hover:underline"
        >
          모두 읽음
        </button>
      </div>

      {/* 알림 목록 */}
      <div className="max-h-80 overflow-y-auto">
        {!isLoaded && notifications.length === 0 ? (
          <div className="py-8 text-center text-sm text-outline">로딩 중...</div>
        ) : notifications.length === 0 ? (
          <div className="py-8 text-center text-sm text-outline">알림이 없습니다</div>
        ) : (
          notifications.map(notification => (
            <button
              key={notification.id}
              onClick={() => handleClick(notification)}
              className={`w-full px-4 py-3 text-left hover:bg-surface-container-high transition flex gap-3 ${
                notification.readAt === null ? 'bg-primary/5' : ''
              }`}
            >
              <span className="text-base shrink-0 mt-0.5">{getTypeIcon(notification.type)}</span>
              <div className="min-w-0 flex-1">
                <p className={`text-sm truncate ${notification.readAt === null ? 'font-semibold text-on-surface' : 'text-on-surface-variant'}`}>
                  {notification.title}
                </p>
                <p className="text-xs text-outline truncate mt-0.5">{notification.message}</p>
                <p className="text-[10px] text-outline mt-1">{formatTime(notification.createdAt)}</p>
              </div>
              {notification.readAt === null && (
                <span className="w-2 h-2 bg-primary rounded-full shrink-0 mt-2" />
              )}
            </button>
          ))
        )}
      </div>

      {/* 푸터 */}
      <div className="border-t border-outline-variant/15">
        <button
          onClick={() => { onClose(); router.push('/dashboard/notifications') }}
          className="w-full px-4 py-2.5 text-center text-xs text-primary hover:bg-surface-container-high transition"
        >
          전체 보기
        </button>
      </div>
    </div>
  )
}
