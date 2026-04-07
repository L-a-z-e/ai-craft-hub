import { useEffect } from 'react'
import { Redirect } from 'expo-router'
import * as SplashScreen from 'expo-splash-screen'
import { View } from 'react-native'
import { useAuth } from '../hooks/useAuth'

/** Entry Redirect — 인증 상태에 따라 탭 또는 로그인으로 이동 */
export default function Index() {
  const { isLoading, isAuthenticated } = useAuth()

  useEffect(() => {
    if (!isLoading) {
      SplashScreen.hideAsync()
    }
  }, [isLoading])

  if (isLoading) {
    // 스플래시 유지 중 빈 화면
    return <View className="flex-1 bg-surface" />
  }

  if (isAuthenticated) {
    return <Redirect href="/(tabs)/marketplace" />
  }

  return <Redirect href="/(auth)/login" />
}
