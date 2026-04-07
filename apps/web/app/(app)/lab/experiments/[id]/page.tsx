'use client'

import { useState, useEffect, useCallback } from 'react'
import { useParams, useRouter } from 'next/navigation'
import { experimentApi } from '@/lib/lab'
import type { ExperimentResult, ExperimentMetrics } from '@aicrafthub/shared'

export default function ExperimentDetailPage() {
  const params = useParams()
  const router = useRouter()
  const id = params.id as string
  const [experiment, setExperiment] = useState<ExperimentResult | null>(null)
  const [metrics, setMetrics] = useState<ExperimentMetrics | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const fetchData = useCallback(async () => {
    setLoading(true)
    try {
      const exp = await experimentApi.getById(id)
      setExperiment(exp)
      if (exp.status === 'RUNNING' || exp.status === 'COMPLETED') {
        const m = await experimentApi.getMetrics(id)
        setMetrics(m)
      }
    } catch {
      setError('실험 정보를 불러올 수 없습니다.')
    } finally {
      setLoading(false)
    }
  }, [id])

  useEffect(() => { fetchData() }, [fetchData])

  const handleStart = async () => {
    try {
      await experimentApi.start(id)
      await fetchData()
    } catch { setError('시작에 실패했습니다.') }
  }

  const handleComplete = async (winnerVariantId: string) => {
    try {
      await experimentApi.complete(id, winnerVariantId)
      await fetchData()
    } catch { setError('완료 처리에 실패했습니다.') }
  }

  const handleCancel = async () => {
    try {
      await experimentApi.cancel(id)
      await fetchData()
    } catch { setError('취소에 실패했습니다.') }
  }

  if (loading) {
    return <div className="flex justify-center py-16"><div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" /></div>
  }

  if (error || !experiment) {
    return (
      <div className="text-center py-16">
        <p className="text-on-surface-variant">{error || '실험을 찾을 수 없습니다.'}</p>
        <button onClick={() => router.push('/lab/experiments')} className="mt-4 px-4 py-2 bg-primary text-on-primary rounded-lg text-sm">목록으로</button>
      </div>
    )
  }

  return (
    <div className="max-w-4xl mx-auto">
      <div className="flex items-center justify-between mb-6">
        <div>
          <h1 className="text-2xl font-bold text-on-surface">{experiment.name}</h1>
          {experiment.description && <p className="text-on-surface-variant text-sm mt-1">{experiment.description}</p>}
        </div>
        <div className="flex gap-2">
          {experiment.status === 'DRAFT' && (
            <button onClick={handleStart} className="px-3 py-1.5 bg-primary text-on-primary rounded-lg text-sm">시작</button>
          )}
          {experiment.status === 'RUNNING' && (
            <button onClick={handleCancel} className="px-3 py-1.5 bg-surface-container-high text-on-surface rounded-lg text-sm">취소</button>
          )}
        </div>
      </div>

      <div className="grid grid-cols-2 gap-4 mb-6">
        {experiment.variants.map((v) => (
          <div key={v.id} className={`p-4 rounded-xl border ${experiment.winnerVariantId === v.id ? 'border-primary bg-primary/5' : 'border-outline-variant/20 bg-surface-container-low'}`}>
            <div className="flex items-center justify-between mb-2">
              <span className="font-semibold text-on-surface">변형 {v.variantLabel}</span>
              <span className="text-xs text-on-surface-variant">{v.trafficPercentage}%</span>
            </div>
            <p className="text-sm text-on-surface">{v.skillTitle || v.skillId}</p>

            {metrics && (
              <div className="mt-3 space-y-1 text-xs text-on-surface-variant">
                {(() => {
                  const vm = v.variantLabel === 'A' ? metrics.variantA : metrics.variantB
                  return (
                    <>
                      <div className="flex justify-between"><span>노출</span><span>{vm.impressions}</span></div>
                      <div className="flex justify-between"><span>구매</span><span>{vm.purchases}</span></div>
                      <div className="flex justify-between"><span>전환율</span><span>{(vm.conversionRate * 100).toFixed(1)}%</span></div>
                    </>
                  )
                })()}
              </div>
            )}

            {experiment.status === 'RUNNING' && (
              <button onClick={() => handleComplete(v.id)} className="mt-3 w-full px-3 py-1.5 bg-primary/10 text-primary rounded-lg text-xs">우승으로 선정</button>
            )}
            {experiment.winnerVariantId === v.id && (
              <div className="mt-3 text-center text-xs font-semibold text-primary">우승</div>
            )}
          </div>
        ))}
      </div>
    </div>
  )
}
