'use client'

import { useState, type FormEvent } from 'react'
import Link from 'next/link'
import { useRouter } from 'next/navigation'
import { Button, Input, Card } from '@/components/ui'
import { authApi } from '@/lib/auth'
import { ApiError } from '@/lib/api'
import { getOAuthUrl } from '@/lib/config'

function getPasswordStrength(password: string): { level: number; label: string; color: string } {
  if (password.length === 0) return { level: 0, label: '', color: '' }
  let score = 0
  if (password.length >= 8) score++
  if (/[a-zA-Z]/.test(password)) score++
  if (/[0-9]/.test(password)) score++
  if (/[^a-zA-Z0-9]/.test(password)) score++
  if (score <= 2) return { level: 1, label: '약함', color: 'bg-error' }
  if (score === 3) return { level: 2, label: '보통', color: 'bg-tertiary' }
  return { level: 3, label: '강함', color: 'bg-secondary' }
}

export default function RegisterPage() {
  const router = useRouter()
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [nickname, setNickname] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')
  const [isLoading, setIsLoading] = useState(false)

  const strength = getPasswordStrength(password)

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError('')
    setIsLoading(true)

    try {
      await authApi.register({ email, password, nickname })
      router.push('/profile')
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message)
      } else {
        setError('회원가입 중 오류가 발생했습니다')
      }
    } finally {
      setIsLoading(false)
    }
  }

  return (
    <Card variant="outlined" className="space-y-6">
      <div className="text-center">
        <h1 className="text-xl font-bold text-on-surface">회원가입</h1>
        <p className="text-sm text-on-surface-variant mt-1">
          AI Craft Hub의 일원이 되어보세요.
        </p>
      </div>

      <form onSubmit={handleSubmit} className="space-y-4">
        <Input
          label="닉네임"
          type="text"
          placeholder="2~20자, 한글/영문/숫자/밑줄"
          value={nickname}
          onChange={(e) => setNickname(e.target.value)}
          required
          hint="2~20자, 한글/영문/숫자/밑줄만 사용 가능"
        />
        <Input
          label="이메일 주소"
          type="email"
          placeholder="you@example.com"
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          required
        />
        <div className="space-y-1">
          <Input
            label="비밀번호"
            type={showPassword ? 'text' : 'password'}
            placeholder="8자 이상, 영문+숫자+특수문자"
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
          {password.length > 0 && (
            <div className="flex items-center gap-2">
              <div className="flex-1 h-1 rounded-full bg-surface-container-highest overflow-hidden">
                <div
                  className={`h-full rounded-full transition-all duration-300 ${strength.color}`}
                  style={{ width: `${(strength.level / 3) * 100}%` }}
                />
              </div>
              <span className="text-xs text-on-surface-variant font-mono">
                {strength.label}
              </span>
            </div>
          )}
        </div>

        {error && (
          <p className="text-sm text-error text-center">{error}</p>
        )}

        <Button type="submit" className="w-full" size="lg" isLoading={isLoading}>
          회원가입
        </Button>
      </form>

      <div className="relative">
        <div className="absolute inset-0 flex items-center">
          <div className="w-full border-t border-outline-variant/20" />
        </div>
        <div className="relative flex justify-center text-xs">
          <span className="bg-surface-container-low px-3 text-on-surface-variant">또는 소셜 계정으로 가입</span>
        </div>
      </div>

      <div className="space-y-3">
        <Button
          variant="kakao"
          className="w-full"
          size="lg"
          onClick={() => window.location.href = getOAuthUrl('kakao')}
        >
          카카오로 가입
        </Button>
        <Button
          variant="google"
          className="w-full"
          size="lg"
          onClick={() => window.location.href = getOAuthUrl('google')}
        >
          Google로 가입
        </Button>
      </div>

      <p className="text-center text-sm text-on-surface-variant">
        이미 계정이 있으신가요?{' '}
        <Link href="/login" className="text-primary hover:underline font-medium">
          로그인
        </Link>
      </p>
    </Card>
  )
}
