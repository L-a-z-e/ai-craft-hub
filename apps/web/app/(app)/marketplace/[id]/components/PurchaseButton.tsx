'use client'

import { useState, useEffect, useCallback, useMemo, useRef } from 'react'
import { useRouter, useSearchParams } from 'next/navigation'
import { Button } from '@/components/ui'
import { paymentApi } from '@/lib/payment'
import { initTossPayments } from '@/lib/toss-payments'
import { ApiError } from '@/lib/api'

interface PurchaseButtonProps {
  skillId: string
  price: number | null
  skillTitle: string
  authorId: string
  currentUserId: string | null
}

/** 가격을 한국 원화 형식으로 포맷 */
function formatPrice(price: number): string {
  return `₩${price.toLocaleString('ko-KR')}`
}

/** 스킬 구매 버튼 — 접근 권한 확인, 결제 생성, TossPayments 연동 */
export function PurchaseButton({
  skillId,
  price,
  skillTitle,
  authorId,
  currentUserId,
}: PurchaseButtonProps) {
  const router = useRouter()
  const searchParams = useSearchParams()

  const isFree = price == null || price === 0
  const isAuthor = currentUserId != null && currentUserId === authorId
  const needsAccessCheck = !isAuthor && currentUserId != null

  // 접근 확인이 불필요한 경우 초기 상태를 idle로 설정
  const initialStatus = useMemo<'idle' | 'loading' | 'purchased' | 'error'>(
    () => (needsAccessCheck ? 'loading' : 'idle'),
    [needsAccessCheck],
  )

  const [status, setStatus] = useState(initialStatus)
  const [errorMessage, setErrorMessage] = useState('')
  const confirmAttempted = useRef(false)

  // 구매 여부 확인 — 비동기 콜백에서만 setState
  useEffect(() => {
    if (!needsAccessCheck) return

    let cancelled = false
    paymentApi
      .checkAccess(skillId)
      .then((res) => {
        if (!cancelled) setStatus(res.hasAccess ? 'purchased' : 'idle')
      })
      .catch(() => {
        if (!cancelled) setStatus('idle')
      })

    return () => {
      cancelled = true
    }
  }, [skillId, needsAccessCheck])

  // 결제 성공 콜백 처리 — URL 파라미터 기반
  useEffect(() => {
    const paymentStatus = searchParams.get('payment')
    const paymentKey = searchParams.get('paymentKey')
    const orderId = searchParams.get('orderId')
    const amount = searchParams.get('amount')

    if (paymentStatus !== 'success' || !paymentKey || !orderId || !amount) return
    if (confirmAttempted.current) return
    confirmAttempted.current = true

    let cancelled = false
    paymentApi
      .confirm({ orderId, paymentKey, amount: Number(amount) })
      .then(() => {
        if (!cancelled) {
          setStatus('purchased')
          router.replace(`/marketplace/${skillId}`)
        }
      })
      .catch((err) => {
        if (cancelled) return
        if (err instanceof ApiError) {
          setErrorMessage(err.message)
        } else {
          setErrorMessage('결제 승인에 실패했습니다')
        }
        setStatus('error')
      })

    return () => {
      cancelled = true
    }
  }, [skillId, router, searchParams])

  const handlePurchase = useCallback(async () => {
    if (isFree || price == null || !currentUserId) return

    setStatus('loading')
    setErrorMessage('')

    try {
      // 결제 트랜잭션 생성
      const transaction = await paymentApi.create({
        skillId,
        amount: price,
      })

      // TossPayments SDK 결제 팝업
      const tossPayments = await initTossPayments()
      if (!tossPayments) {
        setErrorMessage('결제 서비스 준비 중입니다 (Mock PG 모드)')
        setStatus('error')
        return
      }
      const payment = tossPayments.payment({ customerKey: currentUserId ?? '' })

      await payment.requestPayment({
        method: 'CARD',
        amount: { currency: 'KRW', value: price },
        orderId: transaction.orderId,
        orderName: skillTitle,
        successUrl: `${window.location.origin}/marketplace/${skillId}?payment=success`,
        failUrl: `${window.location.origin}/marketplace/${skillId}?payment=fail`,
      })
    } catch (err) {
      if (err instanceof ApiError) {
        setErrorMessage(err.message)
      } else {
        setErrorMessage('결제 처리 중 오류가 발생했습니다')
      }
      setStatus('error')
    }
  }, [skillId, price, skillTitle, currentUserId, isFree])

  // 작성자 본인인 경우
  if (isAuthor) {
    return (
      <p className="text-sm text-on-surface-variant">
        본인이 작성한 스킬입니다
      </p>
    )
  }

  // 비로그인 상태
  if (currentUserId == null) {
    return (
      <Button variant="primary" size="lg" className="w-full" disabled>
        로그인 후 구매할 수 있습니다
      </Button>
    )
  }

  // 무료 스킬
  if (isFree) {
    return (
      <p className="text-sm font-medium text-secondary">
        무료 스킬 — 자유롭게 사용할 수 있습니다
      </p>
    )
  }

  // 이미 구매한 경우
  if (status === 'purchased') {
    return (
      <div className="flex items-center gap-2 px-4 py-3 bg-secondary/10 rounded-lg">
        <svg width="18" height="18" viewBox="0 0 18 18" fill="none" stroke="currentColor" strokeWidth="2" className="text-secondary">
          <path d="M4 9l3.5 3.5L14 5" />
        </svg>
        <span className="text-sm font-medium text-secondary">
          이미 구매한 스킬입니다
        </span>
      </div>
    )
  }

  return (
    <div className="space-y-2">
      <Button
        variant="primary"
        size="lg"
        className="w-full"
        onClick={handlePurchase}
        disabled={status === 'loading'}
      >
        {status === 'loading' ? '처리 중...' : `${formatPrice(price)} 구매하기`}
      </Button>

      {status === 'error' && errorMessage && (
        <p className="text-sm text-error text-center">{errorMessage}</p>
      )}
    </div>
  )
}
