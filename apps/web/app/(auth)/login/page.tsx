'use client'

import { useState, type FormEvent } from 'react'
import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { Button, Input, Card } from '@/components/ui'
import { authApi } from '@/lib/auth'
import { ApiError } from '@/lib/api'
import { getOAuthUrl } from '@/lib/config'

export default function LoginPage() {
  const router = useRouter()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')
  const [isLoading, setIsLoading] = useState(false)

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError('')
    setIsLoading(true)

    try {
      await authApi.login({ email, password })
      router.push('/profile')
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message)
      } else {
        setError('로그인 중 오류가 발생했습니다')
      }
    } finally {
      setIsLoading(false)
    }
  }

  return (
    <Card variant="outlined" className="space-y-6">
      <div className="text-center">
        <h1 className="text-xl font-bold text-on-surface">로그인</h1>
        <p className="text-sm text-on-surface-variant mt-1">
          환영합니다! 전문가의 도구를 관리하세요.
        </p>
      </div>

      <form onSubmit={handleSubmit} className="space-y-4">
        <Input
          label="이메일 주소"
          type="email"
          placeholder="you@example.com"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
        <Input
          label="비밀번호"
          type={showPassword ? 'text' : 'password'}
          placeholder="비밀번호를 입력하세요"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          required
          rightElement={
            <button
              type="button"
              onClick={() => setShowPassword(!showPassword)}
              className="text-outline hover:text-on-surface text-xs"
            >
              {showPassword ? '숨기기' : '보기'}
            </button>
          }
        />

        {error && (
          <p className="text-sm text-error text-center">{error}</p>
        )}

        <Button type="submit" className="w-full" size="lg" isLoading={isLoading}>
          로그인
        </Button>
      </form>

      <div className="relative">
        <div className="absolute inset-0 flex items-center">
          <div className="w-full border-t border-outline-variant/20" />
        </div>
        <div className="relative flex justify-center text-xs">
          <span className="bg-surface-container-low px-3 text-on-surface-variant">또는</span>
        </div>
      </div>

      <div className="space-y-3">
        <Button
          variant="kakao"
          className="w-full"
          size="lg"
          onClick={() => window.location.href = getOAuthUrl('kakao')}
        >
          <svg width="18" height="18" viewBox="0 0 18 18" fill="currentColor">
            <path d="M9 1C4.58 1 1 3.79 1 7.21c0 2.17 1.44 4.08 3.62 5.18l-.93 3.44c-.08.28.24.5.48.34l4.11-2.71c.24.02.48.03.72.03 4.42 0 8-2.79 8-6.28S13.42 1 9 1z" />
          </svg>
          카카오 로그인
        </Button>
        <Button
          variant="google"
          className="w-full"
          size="lg"
          onClick={() => window.location.href = getOAuthUrl('google')}
        >
          <svg width="18" height="18" viewBox="0 0 18 18">
            <path d="M17.64 9.2c0-.64-.06-1.25-.16-1.84H9v3.49h4.84a4.14 4.14 0 01-1.8 2.71v2.26h2.92A8.78 8.78 0 0017.64 9.2z" fill="#4285F4" />
            <path d="M9 18c2.43 0 4.47-.8 5.96-2.18l-2.92-2.26c-.8.54-1.83.86-3.04.86-2.34 0-4.33-1.58-5.04-3.71H.96v2.33A9 9 0 009 18z" fill="#34A853" />
            <path d="M3.96 10.71A5.41 5.41 0 013.68 9c0-.59.1-1.17.28-1.71V4.96H.96A9 9 0 000 9c0 1.45.35 2.82.96 4.04l3-2.33z" fill="#FBBC05" />
            <path d="M9 3.58c1.32 0 2.51.45 3.44 1.35l2.58-2.59C13.46.89 11.43 0 9 0A9 9 0 00.96 4.96l3 2.33C4.67 5.16 6.66 3.58 9 3.58z" fill="#EA4335" />
          </svg>
          Google 로그인
        </Button>
      </div>

      <p className="text-center text-sm text-on-surface-variant">
        계정이 없으신가요?{' '}
        <Link href="/register" className="text-primary hover:underline font-medium">
          회원가입
        </Link>
      </p>
    </Card>
  )
}
