import { Stack } from 'expo-router'

/** Auth Stack Layout — 로그인/회원가입 화면 */
export default function AuthLayout() {
  return (
    <Stack
      screenOptions={{
        headerShown: false,
        contentStyle: { backgroundColor: '#0b1326' },
        animation: 'slide_from_right',
      }}
    />
  )
}
