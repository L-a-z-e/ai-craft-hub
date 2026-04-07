'use client'

import { useState, useEffect, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import { harnessApi } from '@/lib/lab'
import type { HarnessSummary } from '@aicrafthub/shared'

export default function ExploreHarnessesPage() {
  const router = useRouter()
  const [harnesses, setHarnesses] = useState<HarnessSummary[]>([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const fetchHarnesses = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const result = await harnessApi.listPublic(page)
      setHarnesses(result.items)
      setTotalPages(result.totalPages)
    } catch {
      setError('Harness 목록을 불러올 수 없습니다.')
    } finally {
      setLoading(false)
    }
  }, [page])

  useEffect(() => { fetchHarnesses() }, [fetchHarnesses])

  return (
    <div className="max-w-5xl mx-auto">
      <h1 className="text-2xl font-bold text-on-surface mb-6">공개 Harness 탐색</h1>

      {loading ? (
        <div className="flex justify-center py-16">
          <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
        </div>
      ) : error ? (
        <div className="text-center py-16">
          <p className="text-on-surface-variant">{error}</p>
          <button onClick={fetchHarnesses} className="mt-4 px-4 py-2 bg-primary text-on-primary rounded-lg text-sm">다시 시도</button>
        </div>
      ) : harnesses.length === 0 ? (
        <div className="text-center py-16">
          <p className="text-on-surface-variant">공개된 Harness가 아직 없습니다.</p>
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {harnesses.map((h) => (
              <div
                key={h.id}
                onClick={() => router.push(`/lab/harnesses/${h.id}`)}
                onKeyDown={(e) => { if (e.key === 'Enter') router.push(`/lab/harnesses/${h.id}`) }}
                role="button"
                tabIndex={0}
                className="rounded-xl border border-outline-variant/20 bg-surface-container-low p-4 hover:border-primary/30 hover:shadow-sm transition-all cursor-pointer"
              >
                <h3 className="font-semibold text-on-surface text-sm truncate">{h.name}</h3>
                <p className="text-xs text-on-surface-variant mt-1 line-clamp-2">{h.description || '설명 없음'}</p>
                <div className="flex items-center gap-2 mt-3 text-xs text-on-surface-variant">
                  <span>{h.creatorNickname || '익명'}</span>
                  <span>&middot;</span>
                  <span>스킬 {h.skillCount}개</span>
                </div>
              </div>
            ))}
          </div>

          {totalPages > 1 && (
            <div className="flex justify-center gap-2 mt-6">
              <button onClick={() => setPage((p) => Math.max(0, p - 1))} disabled={page === 0} className="px-4 py-2 text-sm rounded-lg bg-surface-container-high text-on-surface disabled:opacity-30">이전</button>
              <span className="px-4 py-2 text-sm text-on-surface-variant">{page + 1} / {totalPages}</span>
              <button onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))} disabled={page >= totalPages - 1} className="px-4 py-2 text-sm rounded-lg bg-surface-container-high text-on-surface disabled:opacity-30">다음</button>
            </div>
          )}
        </>
      )}
    </div>
  )
}
