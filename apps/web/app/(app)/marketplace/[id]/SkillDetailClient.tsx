'use client'

import { useState, useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { StarRating } from '../components/StarRating'
import { QualityScoreCard } from './components/QualityScoreCard'
import { ReviewSection } from './components/ReviewSection'
import { SimilarSkills } from './components/SimilarSkills'
import { ReportModal } from './components/ReportModal'
import { userApi } from '@/lib/auth'
import type { QualityScoreData, UserProfile } from '@aicrafthub/shared'

function BackLink() {
  const router = useRouter()
  return (
    <div className="flex items-center gap-2 mb-1">
      <button
        onClick={() => router.push('/marketplace')}
        className="text-sm text-on-surface-variant hover:text-primary"
      >
        &larr; 마켓
      </button>
    </div>
  )
}

function Rating({ value }: { value: number }) {
  return <StarRating value={Math.round(value)} size="md" readonly />
}

interface InteractiveSectionProps {
  skillId: string
  avgRating: number
  reviewCount: number
  qualityScore: QualityScoreData | null
}

function InteractiveSection({ skillId, avgRating, reviewCount, qualityScore }: InteractiveSectionProps) {
  const [user, setUser] = useState<UserProfile | null>(null)
  const [showReport, setShowReport] = useState(false)

  useEffect(() => {
    userApi.getMyProfile().then(setUser).catch(() => { /* 비로그인 상태 — 무시 */ })
  }, [])

  return (
    <>
      {/* 신고 버튼 */}
      {user && (
        <div className="flex justify-end">
          <button
            onClick={() => setShowReport(true)}
            className="text-sm text-on-surface-variant hover:text-error transition-colors"
          >
            신고
          </button>
        </div>
      )}

      {/* AI 품질 점수 */}
      {qualityScore && <QualityScoreCard qualityScore={qualityScore} />}

      {/* 리뷰 섹션 */}
      <ReviewSection
        skillId={skillId}
        avgRating={avgRating}
        reviewCount={reviewCount}
        currentUserId={user?.id ?? null}
      />

      {/* 유사 스킬 추천 */}
      <SimilarSkills skillId={skillId} />

      {/* 신고 모달 */}
      <ReportModal
        open={showReport}
        onClose={() => setShowReport(false)}
        skillId={skillId}
      />
    </>
  )
}

export { BackLink, Rating, InteractiveSection }
