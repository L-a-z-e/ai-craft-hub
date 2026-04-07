import { Slot } from 'expo-router'
import { StatusBar } from 'expo-status-bar'
import * as SplashScreen from 'expo-splash-screen'
import { SafeAreaProvider } from 'react-native-safe-area-context'
import { AuthProvider } from '../lib/auth'
import '../global.css'

// 앱 준비 전 스플래시 유지
SplashScreen.preventAutoHideAsync()

/** Root Layout — AuthProvider, SafeAreaProvider, StatusBar 설정 */
export default function RootLayout() {
  return (
    <SafeAreaProvider>
      <AuthProvider>
        <StatusBar style="light" />
        <Slot />
      </AuthProvider>
    </SafeAreaProvider>
  )
}
