import { useState } from 'react'
import { KeyboardAvoidingView, Platform, Text, View } from 'react-native'
import { Link } from 'expo-router'
import { SafeAreaView } from 'react-native-safe-area-context'
import { Input, Button } from '@aicrafthub/ui'
import { useAuth } from '../../hooks/useAuth'
import { ApiError } from '../../lib/api'

/** 회원가입 화면 */
export default function RegisterScreen() {
  const { register } = useAuth()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [nickname, setNickname] = useState('')
  const [error, setError] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)

  const handleRegister = async () => {
    if (!email.trim() || !password.trim() || !nickname.trim()) {
      setError('모든 필드를 입력해주세요.')
      return
    }

    setError('')
    setIsSubmitting(true)
    try {
      await register({
        email: email.trim(),
        password,
        nickname: nickname.trim(),
      })
    } catch (e) {
      if (e instanceof ApiError) {
        setError(e.message)
      } else {
        setError('회원가입에 실패했습니다. 다시 시도해주세요.')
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
            회원가입
          </Text>
          <Text className="text-base text-on-surface-variant text-center mt-2">
            AI Craft Hub에 가입하세요
          </Text>
        </View>

        {/* 입력 필드 */}
        <View className="gap-4">
          <Input
            label="닉네임"
            placeholder="닉네임을 입력하세요"
            value={nickname}
            onChangeText={setNickname}
            autoCapitalize="none"
          />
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
            autoComplete="new-password"
          />
        </View>

        {/* 에러 메시지 */}
        {error.length > 0 && (
          <Text className="text-error text-sm text-center mt-3">
            {error}
          </Text>
        )}

        {/* 가입 버튼 */}
        <View className="mt-6">
          <Button
            variant="primary"
            size="lg"
            loading={isSubmitting}
            disabled={isSubmitting}
            onPress={handleRegister}
            className="w-full"
          >
            가입하기
          </Button>
        </View>

        {/* 로그인 링크 */}
        <View className="flex-row justify-center mt-6">
          <Text className="text-on-surface-variant text-sm">
            이미 계정이 있으신가요?{' '}
          </Text>
          <Link href="/(auth)/login" className="text-primary text-sm font-semibold">
            로그인
          </Link>
        </View>
      </KeyboardAvoidingView>
    </SafeAreaView>
  )
}
