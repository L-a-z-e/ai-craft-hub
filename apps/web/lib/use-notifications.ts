'use client'

import { useState, useEffect, useCallback, useRef } from 'react'
import { fetchEventSource } from '@microsoft/fetch-event-source'
import type { Notification } from '@aicrafthub/shared'
import { API_BASE } from './config'
import { notificationApi } from './notification'

export function useNotifications() {
  const [unreadCount, setUnreadCount] = useState(0)
  const [notifications, setNotifications] = useState<Notification[]>([])
  const controllerRef = useRef<AbortController | null>(null)

  // 초기 미읽음 수 조회
  useEffect(() => {
    notificationApi.getUnreadCount()
      .then(data => setUnreadCount(data.count))
      .catch(() => {})
  }, [])

  // SSE 연결 (fetch 기반 — cross-origin cookie 지원)
  useEffect(() => {
    const controller = new AbortController()
    controllerRef.current = controller

    fetchEventSource(`${API_BASE}/api/v1/notifications/stream`, {
      credentials: 'include',
      signal: controller.signal,
      onmessage(event) {
        if (event.event === 'notification') {
          const notification: Notification = JSON.parse(event.data)
          setNotifications(prev => [notification, ...prev])
          setUnreadCount(prev => prev + 1)
        }
      },
      onerror() {
        // 재연결 시도 (fetchEventSource가 자동 재시도)
      },
    })

    return () => {
      controller.abort()
      controllerRef.current = null
    }
  }, [])

  const markAsRead = useCallback(async (id: string) => {
    try {
      await notificationApi.markAsRead(id)
      setNotifications(prev =>
        prev.map(n => n.id === id ? { ...n, readAt: new Date().toISOString() } : n),
      )
      setUnreadCount(prev => Math.max(0, prev - 1))
    } catch {
      // 에러 시 무시 (UI 상태 유지)
    }
  }, [])

  const markAllAsRead = useCallback(async () => {
    try {
      await notificationApi.markAllAsRead()
      const now = new Date().toISOString()
      setNotifications(prev => prev.map(n => ({ ...n, readAt: now })))
      setUnreadCount(0)
    } catch {
      // 에러 시 무시
    }
  }, [])

  return { unreadCount, notifications, markAsRead, markAllAsRead }
}
