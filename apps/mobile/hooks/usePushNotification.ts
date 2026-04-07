import { useEffect, useRef } from 'react'
import { useRouter } from 'expo-router'
import * as Notifications from 'expo-notifications'
import { registerForPushNotifications } from '../lib/push'
import { useAuth } from './useAuth'

/** 앱 시작 시 + 인증 후 푸시 토큰 등록, 알림 수신 리스너 */
export function usePushNotification(): void {
  const router = useRouter()
  const { isAuthenticated } = useAuth()
  const notificationResponseListener = useRef<Notifications.Subscription | null>(null)

  // 인증 상태 변경 시 푸시 토큰 등록
  useEffect(() => {
    if (!isAuthenticated) return

    registerForPushNotifications().catch((err) => {
      console.warn('Push token registration failed:', err)
    })
  }, [isAuthenticated])

  // 알림 탭 시 해당 화면으로 이동
  useEffect(() => {
    notificationResponseListener.current =
      Notifications.addNotificationResponseReceivedListener((response) => {
        const data = response.notification.request.content.data as
          | { referenceType?: string; referenceId?: string }
          | undefined

        if (data?.referenceType === 'SKILL' && data.referenceId) {
          router.push(`/skill/${data.referenceId}`)
        } else {
          router.push('/(tabs)/notifications')
        }
      })

    return () => {
      if (notificationResponseListener.current) {
        Notifications.removeNotificationSubscription(
          notificationResponseListener.current,
        )
      }
    }
  }, [router])
}
