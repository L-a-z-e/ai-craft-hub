'use client'

import { Suspense, useState, useEffect, useRef } from 'react'
import { useSearchParams, useRouter } from 'next/navigation'
import PricingCard from './components/PricingCard'
import SubscribeButton from './components/SubscribeButton'
import { Button } from '@/components/ui/Button'
import { subscriptionApi } from '@/lib/subscription'
import { userApi } from '@/lib/auth'
import type { UserProfile } from '@aicrafthub/shared'

const FREE_FEATURES = [
  { text: '스킬 탐색 및 검색', included: true },
  { text: '무료 스킬 다운로드', included: true },
  { text: '스킬 리뷰 작성', included: true },
  { text: '기본 AI 분석', included: true },
  { text: '무제한 다운로드', included: false },
  { text: '고급 AI 분석', included: false },
  { text: '우선 검색 노출', included: false },
]

const PRO_FEATURES = [
  { text: '스킬 탐색 및 검색', included: true },
  { text: '무료 스킬 다운로드', included: true },
  { text: '스킬 리뷰 작성', included: true },
  { text: '기본 AI 분석', included: true },
  { text: '무제한 다운로드', included: true },
  { text: '고급 AI 분석', included: true },
  { text: '우선 검색 노출', included: true },
]

export default function PricingPage() {
  return (
    <Suspense fallback={
      <div className="flex justify-center items-center min-h-[400px]">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary" />
      </div>
    }>
      <PricingContent />
    </Suspense>
  )
}

function PricingContent() {
  const [user, setUser] = useState<UserProfile | null>(null)
  const [loading, setLoading] = useState(true)
  const searchParams = useSearchParams()
  const router = useRouter()

  const billingProcessed = useRef(false)

  useEffect(() => {
    async function init() {
      // 사용자 정보 로드
      try {
        const profile = await userApi.getMyProfile()
        setUser(profile)
      } catch {
        // 비로그인 상태
      } finally {
        setLoading(false)
      }

      // billing success 콜백 처리 (한 번만)
      if (billingProcessed.current) return
      const billing = searchParams.get('billing')
      const authKey = searchParams.get('authKey')
      const customerKey = searchParams.get('customerKey')

      if (billing === 'success' && authKey && customerKey) {
        billingProcessed.current = true
        try {
          await subscriptionApi.subscribe({ authKey, customerKey })
          window.history.replaceState(null, '', '/pricing?subscription=success')
          window.location.reload()
        } catch {
          window.history.replaceState(null, '', '/pricing?subscription=fail')
          window.location.reload()
        }
      }
    }
    init()
  }, [searchParams])

  const subscriptionStatus = searchParams.get('subscription')

  if (loading) {
    return (
      <div className="flex justify-center items-center min-h-[400px]">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary" />
      </div>
    )
  }

  return (
    <div className="max-w-4xl mx-auto space-y-8">
      <div className="text-center">
        <h1 className="text-3xl font-bold text-on-surface mb-3">
          플랜 선택
        </h1>
        <p className="text-on-surface-variant">
          Pro 구독으로 AI Craft Hub의 모든 기능을 활용하세요
        </p>
      </div>

      {subscriptionStatus === 'success' && (
        <div className="bg-secondary/10 border border-secondary/30 rounded-xl p-4 text-center">
          <p className="text-secondary font-medium">
            Pro 구독이 시작되었습니다!
          </p>
        </div>
      )}

      {subscriptionStatus === 'fail' && (
        <div className="bg-error/10 border border-error/30 rounded-xl p-4 text-center">
          <p className="text-error font-medium">
            구독 신청에 실패했습니다. 다시 시도해주세요.
          </p>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
        <PricingCard
          name="Free"
          price="₩0"
          period="/월"
          description="AI 스킬 마켓플레이스 시작하기"
          features={FREE_FEATURES}
          action={
            <Button variant="ghost" size="lg" className="w-full" disabled>
              현재 플랜
            </Button>
          }
        />

        <PricingCard
          name="Pro"
          price="₩9,900"
          period="/월"
          description="프리미엄 기능으로 더 많은 가치 창출"
          features={PRO_FEATURES}
          highlighted
          badge="추천"
          action={
            user ? (
              <SubscribeButton userId={user.id} currentTier={user.tier} />
            ) : (
              <Button
                variant="primary"
                size="lg"
                className="w-full"
                onClick={() => router.push('/login')}
              >
                로그인 후 구독
              </Button>
            )
          }
        />
      </div>
    </div>
  )
}
