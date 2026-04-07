import { useState } from 'react'
import { KeyboardAvoidingView, Platform, Text, View } from 'react-native'
import { Link } from 'expo-router'
import { SafeAreaView } from 'react-native-safe-area-context'
import { Input, Button } from '@aicrafthub/ui'
import { useAuth } from '../../hooks/useAuth'
import { ApiError } from '../../lib/api'

/** 로그인 화면 */
export default function LoginScreen() {
  const { login } = useAuth()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleLogin = async () => {
    if (!email.trim() || !password.trim()) {
      setError('이메일과 비밀번호를 입력해주세요.')
      return
    }

    setError('')
    setIsSubmitting(true)
    try {
      await login({ email: email.trim(), password })
    } catch (e) {
      if (e instanceof ApiError) {
        setError(e.message)
      } else {
        setError('로그인에 실패했습니다. 다시 시도해주세요.')
      }
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <SafeAreaView className="flex-1 bg-surface">
      <KeyboardAvoidingView
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        className="flex-1 justify-center px-6"
      >
        {/* 헤더 */}
        <View className="mb-10">
          <Text className="text-3xl font-bold text-on-surface text-center">
            AI Craft Hub
          </Text>
          <Text className="text-base text-on-surface-variant text-center mt-2">
            AI 스킬 마켓플레이스
          </Text>
        </View>

        {/* 입력 필드 */}
        <View className="gap-4">
          <Input
            label="이메일"
            placeholder="email@example.com"
            value={email}
            onChangeText={setEmail}
            keyboardType="email-address"
            autoCapitalize="none"
            autoComplete="email"
          />
          <Input
            label="비밀번호"
            placeholder="비밀번호를 입력하세요"
            value={password}
            onChangeText={setPassword}
            secureTextEntry
            autoComplete="password"
          />
        </View>

        {/* 에러 메시지 */}
        {error.length > 0 && (
          <Text className="text-error text-sm text-center mt-3">
            {error}
          </Text>
        )}

        {/* 로그인 버튼 */}
        <View className="mt-6">
          <Button
            variant="primary"
            size="lg"
            loading={isSubmitting}
            disabled={isSubmitting}
            onPress={handleLogin}
            className="w-full"
          >
            로그인
          </Button>
        </View>

        {/* 회원가입 링크 */}
        <View className="flex-row justify-center mt-6">
          <Text className="text-on-surface-variant text-sm">
            계정이 없으신가요?{' '}
          </Text>
          <Link href="/(auth)/register" className="text-primary text-sm font-semibold">
            회원가입
          </Link>
        </View>
      </KeyboardAvoidingView>
    </SafeAreaView>
  )
}
