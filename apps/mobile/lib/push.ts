import * as Notifications from 'expo-notifications'
import * as Device from 'expo-device'
import { Platform } from 'react-native'
import { api } from './api'

Notifications.setNotificationHandler({
  handleNotification: async () => ({
    shouldShowAlert: true,
    shouldPlaySound: true,
    shouldSetBadge: true,
    shouldShowBanner: true,
    shouldShowList: true,
  }),
})

export async function registerForPushNotifications(): Promise<string | null> {
  if (!Device.isDevice) {
    return null // 시뮬레이터에서는 푸시 불가
  }

  const { status: existingStatus } = await Notifications.getPermissionsAsync()
  let finalStatus = existingStatus

  if (existingStatus !== 'granted') {
    const { status } = await Notifications.requestPermissionsAsync()
    finalStatus = status
  }

  if (finalStatus !== 'granted') {
    return null
  }

  const tokenData = await Notifications.getExpoPushTokenAsync()
  const pushToken = tokenData.data

  // 서버에 디바이스 토큰 등록
  try {
    await api.post('/api/v1/device-tokens', {
      token: pushToken,
      platform: Platform.OS === 'ios' ? 'IOS' : 'ANDROID',
    })
  } catch (e) {
    console.warn('Failed to register push token:', e)
  }

  return pushToken
}

export async function unregisterPushToken(token: string): Promise<void> {
  try {
    await api.delete(`/api/v1/device-tokens/${encodeURIComponent(token)}`)
  } catch (e) {
    console.warn('Failed to unregister push token:', e)
  }
}
