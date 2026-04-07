'use client'

import { useState, useEffect, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import { harnessApi } from '@/lib/lab'
import { ApiError } from '@/lib/api'
import type { HarnessSummary } from '@aicrafthub/shared'

export default function MyHarnessesPage() {
  const router = useRouter()
  const [harnesses, setHarnesses] = useState<HarnessSummary[]>([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [creating, setCreating] = useState(false)

  const fetchHarnesses = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const result = await harnessApi.listMine(page)
      setHarnesses(result.items)
      setTotalPages(result.totalPages)
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        setError('로그인이 필요합니다.')
      } else {
        setError('Harness 목록을 불러올 수 없습니다.')
      }
    } finally {
      setLoading(false)
    }
  }, [page])

  useEffect(() => { fetchHarnesses() }, [fetchHarnesses])

  const handleCreate = async () => {
    setCreating(true)
    try {
      const result = await harnessApi.create({ name: '새 Harness', description: '' })
      router.push(`/lab/harnesses/${result.id}`)
    } catch {
      setError('생성에 실패했습니다.')
      setCreating(false)
    }
  }

  const statusColors: Record<string, string> = {
    DRAFT: 'bg-yellow-100 text-yellow-800',
    PUBLISHED: 'bg-green-100 text-green-800',
    ARCHIVED: 'bg-gray-100 text-gray-600',
  }

  return (
    <div className="max-w-5xl mx-auto">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-on-surface">내 Harness</h1>
        <button
          onClick={handleCreate}
          disabled={creating}
          className="px-4 py-2 bg-primary text-on-primary rounded-lg text-sm disabled:opacity-50"
        >
          {creating ? '생성 중...' : '새 Harness'}
        </button>
      </div>

      {loading ? (
        <div className="flex justify-center py-16">
          <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
        </div>
      ) : error ? (
        <div className="text-center py-16">
          <p className="text-on-surface-variant">{error}</p>
          <button onClick={fetchHarnesses} className="mt-4 px-4 py-2 bg-primary text-on-primary rounded-lg text-sm">
            다시 시도
          </button>
        </div>
      ) : harnesses.length === 0 ? (
        <div className="text-center py-16">
          <p className="text-on-surface-variant mb-4">아직 만든 Harness가 없습니다.</p>
          <button onClick={handleCreate} disabled={creating} className="px-4 py-2 bg-primary text-on-primary rounded-lg text-sm">
            첫 Harness 만들기
          </button>
        </div>
      ) : (
        <>
          <div className="space-y-3">
            {harnesses.map((h) => (
              <div
                key={h.id}
                onClick={() => router.push(`/lab/harnesses/${h.id}`)}
                onKeyDown={(e) => { if (e.key === 'Enter') router.push(`/lab/harnesses/${h.id}`) }}
                role="button"
                tabIndex={0}
                className="flex items-center justify-between p-4 rounded-xl border border-outline-variant/20 bg-surface-container-low hover:border-primary/30 transition-all cursor-pointer"
              >
                <div>
                  <h3 className="font-semibold text-on-surface">{h.name}</h3>
                  <p className="text-sm text-on-surface-variant mt-0.5">{h.description || '설명 없음'}</p>
                  <div className="flex items-center gap-2 mt-1 text-xs text-on-surface-variant">
                    <span>스킬 {h.skillCount}개</span>
                    <span>&middot;</span>
                    <span>{new Date(h.updatedAt).toLocaleDateString('ko-KR')}</span>
                  </div>
                </div>
                <span className={`px-2 py-0.5 rounded text-xs font-medium ${statusColors[h.status] || ''}`}>
                  {h.status}
                </span>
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
