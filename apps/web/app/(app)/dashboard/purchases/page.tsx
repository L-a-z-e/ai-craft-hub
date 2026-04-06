'use client'

import { useState, useEffect, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import { Card, Button, EmptyState } from '@/components/ui'
import { paymentApi } from '@/lib/payment'
import type { PurchaseRecord, PageResponse } from '@aicrafthub/shared'

const PAGE_SIZE = 20

/** 구매 내역 페이지 */
export default function PurchasesPage() {
  const router = useRouter()
  const [purchases, setPurchases] = useState<PurchaseRecord[]>([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  const fetchPurchases = useCallback(async (pageNum: number) => {
    setIsLoading(true)
    setError('')

    try {
      const data: PageResponse<PurchaseRecord> = await paymentApi.getMyPurchases(pageNum, PAGE_SIZE)
      setPurchases(data.items)
      setTotalPages(data.totalPages)
      setPage(data.page)
    } catch {
      setError('구매 내역을 불러오는 데 실패했습니다')
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchPurchases(0)
  }, [fetchPurchases])

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <h1 className="text-2xl font-bold text-on-surface">구매 내역</h1>

      {/* 로딩 상태 */}
      {isLoading && (
        <div className="flex justify-center py-16">
          <div className="w-6 h-6 border-2 border-primary border-t-transparent rounded-full animate-spin" />
        </div>
      )}

      {/* 에러 상태 */}
      {!isLoading && error && (
        <Card variant="outlined" className="p-6">
          <p className="text-sm text-error text-center">{error}</p>
          <div className="flex justify-center mt-4">
            <Button variant="secondary" size="sm" onClick={() => fetchPurchases(page)}>
              다시 시도
            </Button>
          </div>
        </Card>
      )}

      {/* 빈 상태 */}
      {!isLoading && !error && purchases.length === 0 && (
        <EmptyState
          title="아직 구매한 스킬이 없습니다"
          description="마켓플레이스에서 스킬을 탐색하고 구매해 보세요"
          icon={
            <svg width="48" height="48" viewBox="0 0 48 48" fill="none" stroke="currentColor" strokeWidth="1.5">
              <rect x="8" y="12" width="32" height="28" rx="3" />
              <path d="M16 12V8a8 8 0 0 1 16 0v4" />
            </svg>
          }
          action={
            <Button variant="primary" size="sm" onClick={() => router.push('/marketplace')}>
              마켓플레이스 둘러보기
            </Button>
          }
        />
      )}

      {/* 구매 목록 */}
      {!isLoading && !error && purchases.length > 0 && (
        <div className="space-y-3">
          {purchases.map((purchase) => (
            <Card
              key={purchase.id}
              variant="outlined"
              className="cursor-pointer hover:brightness-110 transition-all duration-200"
              onClick={() => router.push(`/marketplace/${purchase.skillId}`)}
              role="link"
              tabIndex={0}
              onKeyDown={(e) => {
                if (e.key === 'Enter' || e.key === ' ') {
                  e.preventDefault()
                  router.push(`/marketplace/${purchase.skillId}`)
                }
              }}
            >
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm font-medium text-on-surface">
                    {purchase.skillTitle ?? purchase.skillId}
                  </p>
                  <p className="text-xs text-on-surface-variant mt-1">
                    구매일: {new Date(purchase.purchasedAt).toLocaleDateString('ko-KR', {
                      year: 'numeric',
                      month: 'long',
                      day: 'numeric',
                    })}
                  </p>
                </div>
                <svg width="16" height="16" viewBox="0 0 16 16" fill="none" stroke="currentColor" strokeWidth="1.5" className="text-on-surface-variant shrink-0">
                  <path d="M6 4l4 4-4 4" />
                </svg>
              </div>
            </Card>
          ))}
        </div>
      )}

      {/* 페이지네이션 */}
      {!isLoading && totalPages > 1 && (
        <div className="flex items-center justify-center gap-2 pt-4">
          <Button
            variant="secondary"
            size="sm"
            disabled={page === 0}
            onClick={() => fetchPurchases(page - 1)}
          >
            이전
          </Button>
          <span className="text-sm text-on-surface-variant font-mono">
            {page + 1} / {totalPages}
          </span>
          <Button
            variant="secondary"
            size="sm"
            disabled={page >= totalPages - 1}
            onClick={() => fetchPurchases(page + 1)}
          >
            다음
          </Button>
        </div>
      )}
    </div>
  )
}
