'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'
import { experimentApi } from '@/lib/lab'

export default function NewExperimentPage() {
  const router = useRouter()
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')
  const [variantASkillId, setVariantASkillId] = useState('')
  const [variantBSkillId, setVariantBSkillId] = useState('')
  const [trafficA, setTrafficA] = useState(50)
  const [submitting, setSubmitting] = useState(false)
  const [error, setError] = useState('')

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!name.trim() || !variantASkillId.trim() || !variantBSkillId.trim()) {
      setError('모든 필수 항목을 입력해주세요.')
      return
    }
    setSubmitting(true)
    setError('')
    try {
      const result = await experimentApi.create({
        name,
        description: description || undefined,
        variantASkillId,
        variantBSkillId,
        trafficPercentageA: trafficA,
      })
      router.push(`/lab/experiments/${result.id}`)
    } catch {
      setError('실험 생성에 실패했습니다.')
      setSubmitting(false)
    }
  }

  return (
    <div className="max-w-2xl mx-auto">
      <h1 className="text-2xl font-bold text-on-surface mb-6">새 A/B 테스트</h1>

      <form onSubmit={handleSubmit} className="space-y-4">
        <div>
          <label className="block text-sm font-medium text-on-surface mb-1">실험 이름</label>
          <input value={name} onChange={(e) => setName(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-outline-variant/30 bg-surface text-on-surface" placeholder="예: 프롬프트 스타일 A vs B" />
        </div>
        <div>
          <label className="block text-sm font-medium text-on-surface mb-1">설명 (선택)</label>
          <textarea value={description} onChange={(e) => setDescription(e.target.value)} rows={2} className="w-full px-3 py-2 rounded-lg border border-outline-variant/30 bg-surface text-on-surface" />
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <label className="block text-sm font-medium text-on-surface mb-1">변형 A 스킬 ID</label>
            <input value={variantASkillId} onChange={(e) => setVariantASkillId(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-outline-variant/30 bg-surface text-on-surface text-sm" placeholder="UUID" />
          </div>
          <div>
            <label className="block text-sm font-medium text-on-surface mb-1">변형 B 스킬 ID</label>
            <input value={variantBSkillId} onChange={(e) => setVariantBSkillId(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-outline-variant/30 bg-surface text-on-surface text-sm" placeholder="UUID" />
          </div>
        </div>
        <div>
          <label className="block text-sm font-medium text-on-surface mb-1">변형 A 트래픽: {trafficA}% / B: {100 - trafficA}%</label>
          <input type="range" min={1} max={99} value={trafficA} onChange={(e) => setTrafficA(Number(e.target.value))} className="w-full" />
        </div>

        {error && <p className="text-sm text-red-500">{error}</p>}

        <div className="flex gap-2">
          <button type="submit" disabled={submitting} className="px-4 py-2 bg-primary text-on-primary rounded-lg text-sm disabled:opacity-50">
            {submitting ? '생성 중...' : '실험 생성'}
          </button>
          <button type="button" onClick={() => router.push('/lab/experiments')} className="px-4 py-2 bg-surface-container-high text-on-surface rounded-lg text-sm">취소</button>
        </div>
      </form>
    </div>
  )
}
