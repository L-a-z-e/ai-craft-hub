'use client'

import { useState, useEffect, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import { experimentApi } from '@/lib/lab'
import { ApiError } from '@/lib/api'
import type { ExperimentResult } from '@aicrafthub/shared'

export default function ExperimentsPage() {
  const router = useRouter()
  const [experiments, setExperiments] = useState<ExperimentResult[]>([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const fetchExperiments = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const result = await experimentApi.listMine(page)
      setExperiments(result.items)
      setTotalPages(result.totalPages)
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        setError('로그인이 필요합니다.')
      } else {
        setError('실험 목록을 불러올 수 없습니다.')
      }
    } finally {
      setLoading(false)
    }
  }, [page])

  useEffect(() => { fetchExperiments() }, [fetchExperiments])

  const statusColors: Record<string, string> = {
    DRAFT: 'bg-yellow-100 text-yellow-800',
    RUNNING: 'bg-blue-100 text-blue-800',
    COMPLETED: 'bg-green-100 text-green-800',
    CANCELLED: 'bg-gray-100 text-gray-600',
  }

  return (
    <div className="max-w-5xl mx-auto">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-bold text-on-surface">A/B 테스트</h1>
        <button
          onClick={() => router.push('/lab/experiments/new')}
          className="px-4 py-2 bg-primary text-on-primary rounded-lg text-sm"
        >
          새 실험
        </button>
      </div>

      {loading ? (
        <div className="flex justify-center py-16">
          <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
        </div>
      ) : error ? (
        <div className="text-center py-16">
          <p className="text-on-surface-variant">{error}</p>
          <button onClick={fetchExperiments} className="mt-4 px-4 py-2 bg-primary text-on-primary rounded-lg text-sm">다시 시도</button>
        </div>
      ) : experiments.length === 0 ? (
        <div className="text-center py-16">
          <p className="text-on-surface-variant mb-4">아직 생성한 실험이 없습니다.</p>
          <button onClick={() => router.push('/lab/experiments/new')} className="px-4 py-2 bg-primary text-on-primary rounded-lg text-sm">첫 실험 만들기</button>
        </div>
      ) : (
        <>
          <div className="space-y-3">
            {experiments.map((exp) => (
              <div
                key={exp.id}
                onClick={() => router.push(`/lab/experiments/${exp.id}`)}
                onKeyDown={(e) => { if (e.key === 'Enter') router.push(`/lab/experiments/${exp.id}`) }}
                role="button"
                tabIndex={0}
                className="flex items-center justify-between p-4 rounded-xl border border-outline-variant/20 bg-surface-container-low hover:border-primary/30 transition-all cursor-pointer"
              >
                <div>
                  <h3 className="font-semibold text-on-surface">{exp.name}</h3>
                  <div className="flex items-center gap-3 mt-1 text-xs text-on-surface-variant">
                    <span>A: {exp.variants.find((v) => v.variantLabel === 'A')?.skillTitle || '스킬'}</span>
                    <span>vs</span>
                    <span>B: {exp.variants.find((v) => v.variantLabel === 'B')?.skillTitle || '스킬'}</span>
                  </div>
                </div>
                <span className={`px-2 py-0.5 rounded text-xs font-medium ${statusColors[exp.status] || ''}`}>
                  {exp.status}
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
