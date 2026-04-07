'use client'

import { useState, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import { Button } from '@/components/ui/Button'
import { subscriptionApi } from '@/lib/subscription'
import { initTossPayments } from '@/lib/toss-payments'
import type { UserTier } from '@aicrafthub/shared'

interface SubscribeButtonProps {
  userId: string
  currentTier: UserTier
}

export default function SubscribeButton({
  userId,
  currentTier,
}: SubscribeButtonProps) {
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const router = useRouter()

  const handleSubscribe = useCallback(async () => {
    setLoading(true)
    setError(null)

    try {
      const tossPayments = await initTossPayments()

      if (!tossPayments) {
        // Mock 모드: 직접 subscribe 호출
        await subscriptionApi.subscribe({
          authKey: 'mock_auth_key',
          customerKey: userId,
        })
        router.replace('/pricing?subscription=success')
        return
      }

      const payment = tossPayments.payment({ customerKey: userId })
      await payment.requestBillingAuth({
        method: 'CARD',
        successUrl: `${window.location.origin}/pricing?billing=success`,
        failUrl: `${window.location.origin}/pricing?billing=fail`,
      })
    } catch (err) {
      setError(err instanceof Error ? err.message : '구독 신청에 실패했습니다')
      setLoading(false)
    }
  }, [userId, router])

  if (currentTier === 'PRO') {
    return (
      <Button variant="secondary" size="lg" className="w-full" disabled>
        현재 구독 중
      </Button>
    )
  }

  return (
    <div>
      <Button
        variant="primary"
        size="lg"
        className="w-full"
        onClick={handleSubscribe}
        isLoading={loading}
      >
        Pro 구독 시작
      </Button>
      {error && <p className="text-error text-sm mt-2 text-center">{error}</p>}
    </div>
  )
}
