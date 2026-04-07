'use client'

import { useRouter } from 'next/navigation'

export default function LabPage() {
  const router = useRouter()

  const sections = [
    {
      title: 'Harness 빌더',
      description: '여러 스킬을 하나의 워크플로우로 조합합니다.',
      href: '/lab/harnesses',
      icon: '🔧',
    },
    {
      title: '공개 Harness 탐색',
      description: '다른 사용자가 만든 스킬 조합을 탐색합니다.',
      href: '/lab/harnesses/explore',
      icon: '🔍',
    },
    {
      title: 'A/B 테스트',
      description: '스킬 변형의 성과를 비교 분석합니다.',
      href: '/lab/experiments',
      icon: '📊',
    },
    {
      title: '조합 분석',
      description: 'AI로 스킬 간 시너지와 호환성을 분석합니다.',
      href: '/lab/composition',
      icon: '🧪',
    },
  ]

  return (
    <div className="max-w-5xl mx-auto">
      <h1 className="text-2xl font-bold text-on-surface mb-2">Craft Lab</h1>
      <p className="text-on-surface-variant mb-8">스킬을 조합하고, 테스트하고, 최적화하세요.</p>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
        {sections.map((section) => (
          <div
            key={section.href}
            onClick={() => router.push(section.href)}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault()
                router.push(section.href)
              }
            }}
            role="button"
            tabIndex={0}
            className="rounded-xl border border-outline-variant/20 bg-surface-container-low p-6 hover:border-primary/30 hover:shadow-sm transition-all cursor-pointer"
          >
            <div className="text-3xl mb-3">{section.icon}</div>
            <h2 className="font-semibold text-on-surface mb-1">{section.title}</h2>
            <p className="text-sm text-on-surface-variant">{section.description}</p>
          </div>
        ))}
      </div>
    </div>
  )
}
