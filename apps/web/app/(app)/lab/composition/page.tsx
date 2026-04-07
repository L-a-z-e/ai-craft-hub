'use client'

import { useState } from 'react'
import { compositionApi } from '@/lib/lab'
import type { CompositionAnalysis } from '@aicrafthub/shared'

export default function CompositionPage() {
  const [skillIdsInput, setSkillIdsInput] = useState('')
  const [result, setResult] = useState<CompositionAnalysis | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState('')

  const handleAnalyze = async () => {
    const ids = skillIdsInput.split(/[\n,]/).map((s) => s.trim()).filter(Boolean)
    if (ids.length < 2) {
      setError('최소 2개의 스킬 ID를 입력해주세요.')
      return
    }
    if (ids.length > 10) {
      setError('최대 10개까지 분석 가능합니다.')
      return
    }
    setLoading(true)
    setError('')
    setResult(null)
    try {
      const analysis = await compositionApi.analyze(ids)
      setResult(analysis)
    } catch {
      setError('분석에 실패했습니다. 스킬 ID를 확인해주세요.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="max-w-4xl mx-auto">
      <h1 className="text-2xl font-bold text-on-surface mb-2">스킬 조합 분석</h1>
      <p className="text-on-surface-variant mb-6">AI로 스킬 간 시너지와 호환성을 분석합니다.</p>

      <div className="mb-6">
        <label className="block text-sm font-medium text-on-surface mb-1">스킬 ID (줄바꿈 또는 쉼표로 구분, 2~10개)</label>
        <textarea
          value={skillIdsInput}
          onChange={(e) => setSkillIdsInput(e.target.value)}
          rows={4}
          className="w-full px-3 py-2 rounded-lg border border-outline-variant/30 bg-surface text-on-surface text-sm font-mono"
          placeholder="스킬 UUID를 입력하세요..."
        />
        <button
          onClick={handleAnalyze}
          disabled={loading}
          className="mt-2 px-4 py-2 bg-primary text-on-primary rounded-lg text-sm disabled:opacity-50"
        >
          {loading ? '분석 중...' : '분석'}
        </button>
      </div>

      {error && <p className="text-sm text-red-500 mb-4">{error}</p>}

      {result && (
        <div className="space-y-6">
          <div className="p-6 rounded-xl border border-outline-variant/20 bg-surface-container-low">
            <h2 className="text-lg font-semibold text-on-surface mb-3">시너지 점수</h2>
            <div className="flex items-center gap-4">
              <div className="text-4xl font-bold text-primary">{(result.synergyScore * 100).toFixed(0)}</div>
              <div className="flex-1">
                <div className="w-full h-3 bg-surface-container-high rounded-full overflow-hidden">
                  <div className="h-full bg-primary rounded-full transition-all" style={{ width: `${result.synergyScore * 100}%` }} />
                </div>
              </div>
            </div>
          </div>

          {result.compatibility.length > 0 && (
            <div className="p-6 rounded-xl border border-outline-variant/20 bg-surface-container-low">
              <h2 className="text-lg font-semibold text-on-surface mb-3">호환성 분석</h2>
              <div className="space-y-3">
                {result.compatibility.map((pair, i) => (
                  <div key={i} className="flex items-start gap-3">
                    <div className="text-sm font-semibold text-primary min-w-[40px]">{(pair.score * 100).toFixed(0)}%</div>
                    <div>
                      <div className="text-sm text-on-surface">{pair.skillA} &harr; {pair.skillB}</div>
                      <div className="text-xs text-on-surface-variant mt-0.5">{pair.reason}</div>
                    </div>
                  </div>
                ))}
              </div>
            </div>
          )}

          {result.usageTips.length > 0 && (
            <div className="p-6 rounded-xl border border-outline-variant/20 bg-surface-container-low">
              <h2 className="text-lg font-semibold text-on-surface mb-3">활용 팁</h2>
              <ul className="space-y-2">
                {result.usageTips.map((tip, i) => (
                  <li key={i} className="text-sm text-on-surface flex gap-2">
                    <span className="text-primary font-semibold">{i + 1}.</span>
                    {tip}
                  </li>
                ))}
              </ul>
            </div>
          )}

          {result.suggestedOrdering.length > 0 && (
            <div className="p-6 rounded-xl border border-outline-variant/20 bg-surface-container-low">
              <h2 className="text-lg font-semibold text-on-surface mb-3">추천 실행 순서</h2>
              <div className="flex items-center gap-2 flex-wrap">
                {result.suggestedOrdering.map((id, i) => (
                  <div key={id} className="flex items-center gap-1">
                    {i > 0 && <span className="text-on-surface-variant">&rarr;</span>}
                    <span className="px-2 py-1 bg-primary/10 text-primary rounded text-xs font-mono">{id.slice(0, 8)}</span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  )
}
