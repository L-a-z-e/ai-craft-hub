'use client'

import { useState, useEffect, useCallback } from 'react'
import { Card } from '@/components/ui/Card'
import { Badge } from '@/components/ui/Badge'
import { Button } from '@/components/ui/Button'
import { EmptyState } from '@/components/ui/EmptyState'
import { subscriptionApi } from '@/lib/subscription'
import type { SubscriptionInfo, SubscriptionPaymentLog } from '@aicrafthub/shared'

export default function SubscriptionPage() {
  const [subscription, setSubscription] = useState<SubscriptionInfo | null>(null)
  const [paymentLogs, setPaymentLogs] = useState<SubscriptionPaymentLog[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [cancelling, setCancelling] = useState(false)

  const loadData = useCallback(async () => {
    setError(null)
    try {
      const [sub, logs] = await Promise.all([
        subscriptionApi.getMySubscription(),
        subscriptionApi.getPaymentLogs(),
      ])
      setSubscription(sub)
      setPaymentLogs(logs)
    } catch (err) {
      if (err instanceof Error && 'status' in err && (err as { status: number }).status !== 404) {
        setError('구독 정보를 불러오는 데 실패했습니다')
      }
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData])

  const handleCancel = useCallback(async () => {
    if (!confirm('구독을 취소하시겠습니까? 현재 기간이 끝날 때까지 Pro 기능을 이용할 수 있습니다.')) return
    setCancelling(true)
    try {
      const result = await subscriptionApi.cancel()
      setSubscription(result)
    } catch {
      alert('구독 취소에 실패했습니다.')
    } finally {
      setCancelling(false)
    }
  }, [])

  if (loading) {
    return (
      <div className="flex justify-center items-center min-h-[400px]">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary" />
      </div>
    )
  }

  const statusBadge = (status: string) => {
    const map: Record<string, 'success' | 'warning' | 'error' | 'default'> = {
      ACTIVE: 'success',
      CANCELLED: 'warning',
      EXPIRED: 'error',
      PAST_DUE: 'error',
    }
    return <Badge variant={map[status] || 'default'}>{status}</Badge>
  }

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <h1 className="text-2xl font-bold text-on-surface">구독 관리</h1>

      {error && (
        <div className="rounded-lg bg-error/10 p-4 text-error text-sm">
          {error}
          <button onClick={loadData} className="ml-3 underline">다시 시도</button>
        </div>
      )}

      {!error && !subscription && (
        <EmptyState
          title="활성 구독이 없습니다"
          description="Pro 구독으로 프리미엄 기능을 이용해보세요."
          action={
            <Button variant="primary" onClick={() => (window.location.href = '/pricing')}>
              플랜 보기
            </Button>
          }
        />
      )}

      {subscription && (
        <>
          <Card className="p-6">
            <div className="flex items-center justify-between mb-4">
              <h2 className="text-lg font-semibold text-on-surface">현재 구독</h2>
              {statusBadge(subscription.status)}
            </div>
            <div className="grid grid-cols-2 gap-4 text-sm">
              <div>
                <p className="text-on-surface-variant">플랜</p>
                <p className="text-on-surface font-medium">{subscription.plan}</p>
              </div>
              <div>
                <p className="text-on-surface-variant">현재 기간</p>
                <p className="text-on-surface font-medium">
                  {subscription.currentPeriodStart.slice(0, 10)} ~ {subscription.currentPeriodEnd.slice(0, 10)}
                </p>
              </div>
              {subscription.cancelledAt && (
                <div className="col-span-2">
                  <p className="text-on-surface-variant">취소일</p>
                  <p className="text-on-surface font-medium">{subscription.cancelledAt.slice(0, 10)}</p>
                </div>
              )}
            </div>

            {subscription.status === 'ACTIVE' && (
              <div className="mt-6 pt-4 border-t border-surface-container-high">
                <Button
                  variant="danger"
                  size="sm"
                  onClick={handleCancel}
                  isLoading={cancelling}
                >
                  구독 취소
                </Button>
                <p className="text-on-surface-variant text-xs mt-2">
                  취소 후에도 {subscription.currentPeriodEnd.slice(0, 10)}까지 Pro 기능을 이용할 수 있습니다.
                </p>
              </div>
            )}
          </Card>

          {paymentLogs.length > 0 && (
            <Card className="p-6">
              <h2 className="text-lg font-semibold text-on-surface mb-4">결제 이력</h2>
              <div className="space-y-3">
                {paymentLogs.map((log) => (
                  <div key={log.id} className="flex items-center justify-between py-2 border-b border-surface-container last:border-0">
                    <div>
                      <p className="text-sm text-on-surface">{log.orderId}</p>
                      <p className="text-xs text-on-surface-variant">{log.createdAt.slice(0, 10)}</p>
                    </div>
                    <div className="flex items-center gap-3">
                      <span className="text-sm font-medium text-on-surface">
                        {log.amount.toLocaleString()}원
                      </span>
                      <Badge variant={log.status === 'SUCCESS' ? 'success' : 'error'} size="sm">
                        {log.status === 'SUCCESS' ? '성공' : '실패'}
                      </Badge>
                    </div>
                  </div>
                ))}
              </div>
            </Card>
          )}
        </>
      )}
    </div>
  )
}
