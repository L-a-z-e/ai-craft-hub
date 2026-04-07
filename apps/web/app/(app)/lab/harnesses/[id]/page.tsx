'use client'

import { useState, useEffect, useCallback } from 'react'
import { useParams, useRouter } from 'next/navigation'
import { harnessApi } from '@/lib/lab'
import type { HarnessDetail } from '@aicrafthub/shared'

export default function HarnessDetailPage() {
  const params = useParams()
  const router = useRouter()
  const id = params.id as string
  const [harness, setHarness] = useState<HarnessDetail | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(false)
  const [name, setName] = useState('')
  const [description, setDescription] = useState('')

  const fetchHarness = useCallback(async () => {
    setLoading(true)
    try {
      const result = await harnessApi.getById(id)
      setHarness(result)
      setName(result.name)
      setDescription(result.description || '')
    } catch {
      setError('Harness를 불러올 수 없습니다.')
    } finally {
      setLoading(false)
    }
  }, [id])

  useEffect(() => { fetchHarness() }, [fetchHarness])

  const handleSave = async () => {
    try {
      await harnessApi.update(id, { name, description })
      setEditing(false)
      await fetchHarness()
    } catch {
      setError('저장에 실패했습니다.')
    }
  }

  const handlePublish = async () => {
    try {
      await harnessApi.publish(id)
      await fetchHarness()
    } catch {
      setError('발행에 실패했습니다.')
    }
  }

  const handleRemoveSkill = async (skillId: string) => {
    try {
      await harnessApi.removeSkill(id, skillId)
      await fetchHarness()
    } catch {
      setError('스킬 제거에 실패했습니다.')
    }
  }

  if (loading) {
    return (
      <div className="flex justify-center py-16">
        <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
      </div>
    )
  }

  if (error || !harness) {
    return (
      <div className="text-center py-16">
        <p className="text-on-surface-variant">{error || 'Harness를 찾을 수 없습니다.'}</p>
        <button onClick={() => router.push('/lab/harnesses')} className="mt-4 px-4 py-2 bg-primary text-on-primary rounded-lg text-sm">목록으로</button>
      </div>
    )
  }

  return (
    <div className="max-w-4xl mx-auto">
      <div className="flex items-center justify-between mb-6">
        {editing ? (
          <div className="flex-1 space-y-2">
            <input value={name} onChange={(e) => setName(e.target.value)} className="w-full px-3 py-2 rounded-lg border border-outline-variant/30 bg-surface text-on-surface text-lg font-bold" />
            <textarea value={description} onChange={(e) => setDescription(e.target.value)} rows={2} className="w-full px-3 py-2 rounded-lg border border-outline-variant/30 bg-surface text-on-surface text-sm" placeholder="설명" />
            <div className="flex gap-2">
              <button onClick={handleSave} className="px-3 py-1.5 bg-primary text-on-primary rounded-lg text-sm">저장</button>
              <button onClick={() => setEditing(false)} className="px-3 py-1.5 bg-surface-container-high text-on-surface rounded-lg text-sm">취소</button>
            </div>
          </div>
        ) : (
          <div>
            <h1 className="text-2xl font-bold text-on-surface">{harness.name}</h1>
            <p className="text-on-surface-variant text-sm mt-1">{harness.description || '설명 없음'}</p>
          </div>
        )}
        <div className="flex gap-2 ml-4">
          {!editing && (
            <button onClick={() => setEditing(true)} className="px-3 py-1.5 bg-surface-container-high text-on-surface rounded-lg text-sm">편집</button>
          )}
          {harness.status === 'DRAFT' && (
            <button onClick={handlePublish} className="px-3 py-1.5 bg-primary text-on-primary rounded-lg text-sm">발행</button>
          )}
        </div>
      </div>

      <div className="mb-6">
        <h2 className="text-lg font-semibold text-on-surface mb-3">스킬 ({harness.skills.length})</h2>
        {harness.skills.length === 0 ? (
          <p className="text-on-surface-variant text-sm py-8 text-center">아직 추가된 스킬이 없습니다.</p>
        ) : (
          <div className="space-y-2">
            {harness.skills.sort((a, b) => a.orderIndex - b.orderIndex).map((skill) => (
              <div key={skill.skillId} className="flex items-center justify-between p-3 rounded-lg border border-outline-variant/20 bg-surface-container-low">
                <div className="flex items-center gap-3">
                  <span className="w-6 h-6 rounded-full bg-primary/10 text-primary text-xs flex items-center justify-center font-semibold">{skill.orderIndex + 1}</span>
                  <span className="text-on-surface text-sm font-medium">{skill.skillTitle || skill.skillId}</span>
                </div>
                <button onClick={() => handleRemoveSkill(skill.skillId)} className="text-xs text-on-surface-variant hover:text-red-500 transition-colors">제거</button>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  )
}
