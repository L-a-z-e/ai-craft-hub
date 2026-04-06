'use client'

import { Suspense, useState, useEffect, useMemo } from 'react'
import { useSearchParams } from 'next/navigation'
import { API_BASE } from '@/lib/config'

export default function VerifyEmailPage() {
  return (
    <Suspense fallback={
      <div className="min-h-screen bg-surface flex items-center justify-center p-4">
        <div className="w-12 h-12 border-4 border-primary/30 border-t-primary rounded-full animate-spin" />
      </div>
    }>
      <VerifyEmailContent />
    </Suspense>
  )
}

function VerifyEmailContent() {
  const searchParams = useSearchParams()
  const token = searchParams.get('token')
  const initialStatus = useMemo(() => (token ? 'loading' : 'error') as 'loading' | 'success' | 'error', [token])
  const [status, setStatus] = useState(initialStatus)
  const [message, setMessage] = useState(token ? '' : '유효하지 않은 인증 링크입니다.')

  useEffect(() => {
    if (!token) return

    fetch(`${API_BASE}/api/v1/email/verify?token=${token}`, {
      credentials: 'include',
    })
      .then(async (res) => {
        const data = await res.json()
        if (data.success) {
          setStatus('success')
          setMessage('이메일 인증이 완료되었습니다!')
        } else {
          setStatus('error')
          setMessage(data.error?.message || '인증에 실패했습니다.')
        }
      })
      .catch(() => {
        setStatus('error')
        setMessage('서버에 연결할 수 없습니다.')
      })
  }, [token])

  return (
    <div className="min-h-screen bg-surface flex items-center justify-center p-4">
      <div className="w-full max-w-md bg-surface-container rounded-2xl p-8 text-center">
        {status === 'loading' && (
          <>
            <div className="w-12 h-12 border-4 border-primary/30 border-t-primary rounded-full animate-spin mx-auto mb-4" />
            <p className="text-on-surface-variant">이메일 인증 중...</p>
          </>
        )}
        {status === 'success' && (
          <>
            <div className="w-16 h-16 bg-primary/10 rounded-full flex items-center justify-center mx-auto mb-4">
              <svg width="32" height="32" viewBox="0 0 24 24" fill="none" className="text-primary">
                <path d="M5 13l4 4L19 7" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </div>
            <h1 className="text-xl font-bold text-on-surface mb-2">인증 완료</h1>
            <p className="text-on-surface-variant mb-6">{message}</p>
            <a
              href="/dashboard"
              className="inline-block px-6 py-2.5 bg-primary text-on-primary rounded-lg font-medium hover:bg-primary/90 transition"
            >
              대시보드로 이동
            </a>
          </>
        )}
        {status === 'error' && (
          <>
            <div className="w-16 h-16 bg-error/10 rounded-full flex items-center justify-center mx-auto mb-4">
              <svg width="32" height="32" viewBox="0 0 24 24" fill="none" className="text-error">
                <path d="M18 6L6 18M6 6l12 12" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" />
              </svg>
            </div>
            <h1 className="text-xl font-bold text-on-surface mb-2">인증 실패</h1>
            <p className="text-on-surface-variant mb-6">{message}</p>
            <a
              href="/login"
              className="inline-block px-6 py-2.5 bg-surface-container-high text-on-surface rounded-lg font-medium hover:bg-surface-container-highest transition"
            >
              로그인 페이지로
            </a>
          </>
        )}
      </div>
    </div>
  )
}
