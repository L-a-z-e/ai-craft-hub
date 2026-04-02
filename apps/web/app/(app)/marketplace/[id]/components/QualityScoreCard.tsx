'use client'

import { Card } from '@/components/ui/Card'
import type { QualityScoreData } from '@aicrafthub/shared'

const CRITERIA_LABELS: Record<string, string> = {
  structure: '구조',
  clarity: '명확성',
  completeness: '완성도',
  reusability: '재사용성',
  best_practices: '모범 사례',
}

interface QualityScoreCardProps {
  qualityScore: QualityScoreData
}

export function QualityScoreCard({ qualityScore }: QualityScoreCardProps) {
  const overallPercent = Math.round(qualityScore.score * 100)

  return (
    <Card>
      <div className="p-4 sm:p-6">
        <h3 className="text-lg font-semibold text-on-surface mb-4">AI 품질 분석</h3>

        {/* 전체 점수 */}
        <div className="flex items-center gap-4 mb-6">
          <div className="relative w-16 h-16">
            <svg className="w-16 h-16 -rotate-90" viewBox="0 0 36 36">
              <path
                d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
                fill="none"
                stroke="currentColor"
                strokeWidth="3"
                className="text-surface-variant/30"
              />
              <path
                d="M18 2.0845 a 15.9155 15.9155 0 0 1 0 31.831 a 15.9155 15.9155 0 0 1 0 -31.831"
                fill="none"
                stroke="currentColor"
                strokeWidth="3"
                strokeDasharray={`${overallPercent}, 100`}
                className={overallPercent >= 70 ? 'text-tertiary' : overallPercent >= 40 ? 'text-yellow-500' : 'text-error'}
              />
            </svg>
            <span className="absolute inset-0 flex items-center justify-center text-sm font-bold text-on-surface">
              {overallPercent}
            </span>
          </div>
          <div>
            <p className="text-sm text-on-surface-variant">전체 품질 점수</p>
            <p className="text-2xl font-bold text-on-surface">{(qualityScore.score * 100).toFixed(0)}점</p>
          </div>
        </div>

        {/* 항목별 점수 */}
        <div className="space-y-3">
          {Object.entries(qualityScore.breakdown).map(([key, value]) => (
            <div key={key}>
              <div className="flex justify-between text-sm mb-1">
                <span className="text-on-surface-variant">{CRITERIA_LABELS[key] ?? key}</span>
                <span className="text-on-surface font-medium">{Math.round(value * 100)}%</span>
              </div>
              <div className="w-full h-2 bg-surface-variant/30 rounded-full overflow-hidden">
                <div
                  className={`h-full rounded-full transition-all w-[var(--bar-w)] ${
                    value >= 0.7 ? 'bg-tertiary' : value >= 0.4 ? 'bg-yellow-500' : 'bg-error'
                  }`}
                  style={{ '--bar-w': `${value * 100}%` } as React.CSSProperties}
                />
              </div>
            </div>
          ))}
        </div>
      </div>
    </Card>
  )
}
