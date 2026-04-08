import { useCallback, useRef, useState } from 'react'
import { useFocusEffect } from 'expo-router'
import { notificationApi } from '../lib/notification'
import type { Notification } from '@aicrafthub/shared'

interface UseNotificationsReturn {
  notifications: Notification[]
  unreadCount: number
  isLoading: boolean
  isRefreshing: boolean
  hasMore: boolean
  refresh: () => Promise<void>
  loadMore: () => Promise<void>
  markAsRead: (id: string) => Promise<void>
  markAllAsRead: () => Promise<void>
}

export function useNotifications(): UseNotificationsReturn {
  const [notifications, setNotifications] = useState<Notification[]>([])
  const [unreadCount, setUnreadCount] = useState(0)
  const [isLoading, setIsLoading] = useState(true)
  const [isRefreshing, setIsRefreshing] = useState(false)
  const [hasMore, setHasMore] = useState(true)
  const pageRef = useRef(0)

  const fetchNotifications = useCallback(async (page: number, reset: boolean) => {
    const result = await notificationApi.list(page, 20)
    if (reset) {
      setNotifications(result.items)
    } else {
      setNotifications((prev) => [...prev, ...result.items])
    }
    setHasMore(page + 1 < result.totalPages)
    pageRef.current = page
  }, [])

  const fetchUnreadCount = useCallback(async () => {
    const result = await notificationApi.unreadCount()
    setUnreadCount(result.count)
  }, [])

  const loadInitial = useCallback(async () => {
    setIsLoading(true)
    try {
      await Promise.all([fetchNotifications(0, true), fetchUnreadCount()])
    } catch {
      // 초기 로딩 실패 시 빈 상태 유지
    } finally {
      setIsLoading(false)
    }
  }, [fetchNotifications, fetchUnreadCount])

  // 화면 포커스 시 자동 갱신
  useFocusEffect(
    useCallback(() => {
      loadInitial()
    }, [loadInitial]),
  )

  const refresh = useCallback(async () => {
    setIsRefreshing(true)
    try {
      await Promise.all([fetchNotifications(0, true), fetchUnreadCount()])
    } catch {
      // 새로고침 실패 무시
    } finally {
      setIsRefreshing(false)
    }
  }, [fetchNotifications, fetchUnreadCount])

  const loadMore = useCallback(async () => {
    if (!hasMore || isLoading) return
    try {
      await fetchNotifications(pageRef.current + 1, false)
    } catch {
      // 추가 로딩 실패 무시
    }
  }, [hasMore, isLoading, fetchNotifications])

  const markAsRead = useCallback(async (id: string) => {
    await notificationApi.markAsRead(id)
    setNotifications((prev) =>
      prev.map((n) => (n.id === id ? { ...n, readAt: new Date().toISOString() } : n)),
    )
    setUnreadCount((prev) => Math.max(0, prev - 1))
  }, [])

  const markAllAsRead = useCallback(async () => {
    await notificationApi.markAllAsRead()
    const now = new Date().toISOString()
    setNotifications((prev) => prev.map((n) => ({ ...n, readAt: now })))
    setUnreadCount(0)
  }, [])

  return {
    notifications,
    unreadCount,
    isLoading,
    isRefreshing,
    hasMore,
    refresh,
    loadMore,
    markAsRead,
    markAllAsRead,
  }
}
