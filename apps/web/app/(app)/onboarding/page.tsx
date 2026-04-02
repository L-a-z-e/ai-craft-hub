'use client'

import { useState, useEffect, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import { Card } from '@/components/ui/Card'
import { Button } from '@/components/ui/Button'
import { api } from '@/lib/api'
import type { Category } from '@aicrafthub/shared'

const ROLES = [
  { id: 'creator', label: '크리에이터', description: 'AI 스킬을 만들고 공유하고 싶어요' },
  { id: 'consumer', label: '소비자', description: '검증된 AI 스킬을 찾고 활용하고 싶어요' },
  { id: 'both', label: '둘 다', description: '스킬을 만들기도 하고 활용하기도 해요' },
] as const

export default function OnboardingPage() {
  const router = useRouter()
  const [step, setStep] = useState(0)
  const [role, setRole] = useState<string | null>(null)
  const [selectedCategories, setSelectedCategories] = useState<string[]>([])
  const [categories, setCategories] = useState<Category[]>([])

  useEffect(() => {
    api.get<Category[]>('/api/v1/categories').then(setCategories).catch(() => {})
  }, [])

  const handleComplete = useCallback(async () => {
    try {
      await api.patch<unknown>('/api/v1/users/me/onboarding')
    } catch {
      // 실패해도 대시보드로 이동
    }
    router.push('/dashboard/skills')
  }, [router])

  const handleSkip = async () => {
    await handleComplete()
  }

  return (
    <div className="min-h-[80vh] flex items-center justify-center">
      <div className="max-w-lg w-full mx-auto px-4">
        {/* 진행 바 */}
        <div className="flex gap-2 mb-8">
          {[0, 1, 2].map((i) => (
            <div
              key={i}
              className={`h-1 flex-1 rounded-full transition-colors ${
                i <= step ? 'bg-primary-container' : 'bg-surface-container-high'
              }`}
            />
          ))}
        </div>

        {step === 0 && (
          <Card variant="outlined" className="p-8">
            <h1 className="text-2xl font-bold text-on-surface mb-2">환영합니다!</h1>
            <p className="text-on-surface-variant mb-6">
              어떤 목적으로 AI Craft Hub를 사용하시나요?
            </p>
            <div className="space-y-3">
              {ROLES.map((r) => (
                <button
                  key={r.id}
                  onClick={() => setRole(r.id)}
                  className={`w-full text-left p-4 rounded-lg border transition-colors ${
                    role === r.id
                      ? 'border-primary-container bg-primary-container/10'
                      : 'border-outline-variant hover:border-outline'
                  }`}
                >
                  <p className="font-medium text-on-surface">{r.label}</p>
                  <p className="text-sm text-on-surface-variant">{r.description}</p>
                </button>
              ))}
            </div>
            <div className="mt-6 flex justify-between">
              <Button variant="ghost" size="sm" onClick={handleSkip}>건너뛰기</Button>
              <Button size="sm" disabled={!role} onClick={() => setStep(1)}>다음</Button>
            </div>
          </Card>
        )}

        {step === 1 && (
          <Card variant="outlined" className="p-8">
            <h1 className="text-2xl font-bold text-on-surface mb-2">관심 분야</h1>
            <p className="text-on-surface-variant mb-6">
              관심 있는 카테고리를 선택하세요 (여러 개 선택 가능)
            </p>
            <div className="flex flex-wrap gap-3">
              {categories.map((cat) => (
                <button
                  key={cat.id}
                  onClick={() => {
                    setSelectedCategories((prev) =>
                      prev.includes(cat.id)
                        ? prev.filter((id) => id !== cat.id)
                        : [...prev, cat.id],
                    )
                  }}
                  className={`px-4 py-2 rounded-lg border text-sm transition-colors ${
                    selectedCategories.includes(cat.id)
                      ? 'border-primary-container bg-primary-container/10 text-on-surface'
                      : 'border-outline-variant text-on-surface-variant hover:border-outline'
                  }`}
                >
                  {cat.name}
                </button>
              ))}
            </div>
            <div className="mt-6 flex justify-between">
              <Button variant="ghost" size="sm" onClick={() => setStep(0)}>이전</Button>
              <Button size="sm" onClick={() => setStep(2)}>다음</Button>
            </div>
          </Card>
        )}

        {step === 2 && (
          <Card variant="outlined" className="p-8 text-center">
            <div className="w-16 h-16 rounded-full bg-secondary/20 flex items-center justify-center mx-auto mb-4">
              <svg className="w-8 h-8 text-secondary" fill="none" stroke="currentColor" viewBox="0 0 24 24" strokeWidth={2}>
                <path strokeLinecap="round" strokeLinejoin="round" d="M5 13l4 4L19 7" />
              </svg>
            </div>
            <h1 className="text-2xl font-bold text-on-surface mb-2">준비 완료!</h1>
            <p className="text-on-surface-variant mb-2">
              AI Craft Hub를 사용할 준비가 되었습니다.
            </p>
            <ul className="text-sm text-on-surface-variant text-left space-y-2 mt-4 mb-6">
              <li className="flex items-start gap-2">
                <span className="text-primary mt-0.5">→</span>
                <span><strong>스킬 빌더</strong>에서 AI 활용 체계를 만들어보세요</span>
              </li>
              <li className="flex items-start gap-2">
                <span className="text-primary mt-0.5">→</span>
                <span><strong>마켓플레이스</strong>에서 검증된 스킬을 탐색하세요</span>
              </li>
              <li className="flex items-start gap-2">
                <span className="text-primary mt-0.5">→</span>
                <span><strong>리뷰</strong>로 커뮤니티에 기여하세요</span>
              </li>
            </ul>
            <Button onClick={handleComplete} className="w-full">시작하기</Button>
          </Card>
        )}
      </div>
    </div>
  )
}
