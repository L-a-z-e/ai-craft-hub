'use client'

import { useState, useEffect, useCallback } from 'react'
import { Card } from '@/components/ui/Card'
import { Badge } from '@/components/ui/Badge'
import { Button } from '@/components/ui/Button'
import { EmptyState } from '@/components/ui/EmptyState'
import { dashboardApi } from '@/lib/dashboard'
import type { Settlement, PageResponse } from '@aicrafthub/shared'

export default function SettlementsPage() {
  const [data, setData] = useState<PageResponse<Settlement> | null>(null)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const result = await dashboardApi.getSettlements(page, 20)
      setData(result)
    } catch {
      setError('정산 내역을 불러오는 데 실패했습니다')
    } finally {
      setLoading(false)
    }
  }, [page])

  useEffect(() => {
    loadData()
  }, [loadData])

  if (loading) {
    return (
      <div className="flex justify-center items-center min-h-[400px]">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary" />
      </div>
    )
  }

  if (error) {
    return (
      <div className="max-w-4xl mx-auto">
        <h1 className="text-2xl font-bold text-on-surface mb-6">정산 내역</h1>
        <div className="rounded-lg bg-error/10 p-4 text-error text-sm">
          {error}
          <button onClick={loadData} className="ml-3 underline">다시 시도</button>
        </div>
      </div>
    )
  }

  const settlements = data?.items ?? []

  const statusBadge = (status: string) => {
    const map: Record<string, 'success' | 'warning' | 'default'> = {
      COMPLETED: 'success',
      PROCESSING: 'warning',
      PENDING: 'default',
    }
    const labels: Record<string, string> = {
      COMPLETED: '완료',
      PROCESSING: '처리 중',
      PENDING: '대기',
    }
    return <Badge variant={map[status] || 'default'} size="sm">{labels[status] || status}</Badge>
  }

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <h1 className="text-2xl font-bold text-on-surface">정산 내역</h1>

      {settlements.length === 0 ? (
        <EmptyState
          title="정산 내역이 없습니다"
          description="스킬 판매가 발생하면 정산 내역이 표시됩니다."
        />
      ) : (
        <>
          <Card className="p-0 overflow-hidden">
            <div className="overflow-x-auto">
              <table className="w-full text-sm">
                <thead>
                  <tr className="border-b border-surface-container-high bg-surface-container-low">
                    <th className="text-left py-3 px-4 text-on-surface-variant font-medium">날짜</th>
                    <th className="text-right py-3 px-4 text-on-surface-variant font-medium">총액</th>
                    <th className="text-right py-3 px-4 text-on-surface-variant font-medium">수수료</th>
                    <th className="text-right py-3 px-4 text-on-surface-variant font-medium">정산액</th>
                    <th className="text-right py-3 px-4 text-on-surface-variant font-medium">상태</th>
                  </tr>
                </thead>
                <tbody>
                  {settlements.map((s) => (
                    <tr key={s.id} className="border-b border-surface-container last:border-0">
                      <td className="py-3 px-4 text-on-surface">{s.settledAt?.slice(0, 10) ?? '-'}</td>
                      <td className="py-3 px-4 text-right text-on-surface-variant">₩{s.grossAmount.toLocaleString()}</td>
                      <td className="py-3 px-4 text-right text-on-surface-variant">₩{s.feeAmount.toLocaleString()}</td>
                      <td className="py-3 px-4 text-right text-on-surface font-medium">₩{s.netAmount.toLocaleString()}</td>
                      <td className="py-3 px-4 text-right">{statusBadge(s.status)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </Card>

          {data && data.totalPages > 1 && (
            <div className="flex justify-center gap-2">
              <Button
                variant="ghost"
                size="sm"
                disabled={page === 0}
                onClick={() => setPage(page - 1)}
              >
                이전
              </Button>
              <span className="text-sm text-on-surface-variant py-2">
                {page + 1} / {data.totalPages}
              </span>
              <Button
                variant="ghost"
                size="sm"
                disabled={page >= data.totalPages - 1}
                onClick={() => setPage(page + 1)}
              >
                다음
              </Button>
            </div>
          )}
        </>
      )}
    </div>
  )
}
