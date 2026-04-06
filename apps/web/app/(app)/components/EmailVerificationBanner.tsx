'use client'

import { useState } from 'react'
import { emailApi } from '@/lib/notification'

interface EmailVerificationBannerProps {
  emailVerified: boolean
}

export function EmailVerificationBanner({ emailVerified }: EmailVerificationBannerProps) {
  const [sent, setSent] = useState(false)
  const [sending, setSending] = useState(false)

  if (emailVerified) return null

  async function handleSend() {
    setSending(true)
    try {
      await emailApi.requestVerification()
      setSent(true)
    } catch {
      // 에러 무시
    } finally {
      setSending(false)
    }
  }

  return (
    <div className="bg-tertiary/10 px-4 py-2.5 flex items-center justify-between text-sm">
      <span className="text-on-surface-variant">
        이메일 인증이 필요합니다. 인증 후 모든 기능을 이용할 수 있습니다.
      </span>
      {sent ? (
        <span className="text-primary font-medium shrink-0">인증 메일 발송 완료!</span>
      ) : (
        <button
          onClick={handleSend}
          disabled={sending}
          className="text-primary font-medium hover:underline shrink-0 disabled:opacity-50"
        >
          {sending ? '발송 중...' : '인증 메일 보내기'}
        </button>
      )}
    </div>
  )
}
