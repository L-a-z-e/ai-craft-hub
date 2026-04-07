'use client'

import { useState, useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { StarRating } from '../components/StarRating'
import { QualityScoreCard } from './components/QualityScoreCard'
import { ReviewSection } from './components/ReviewSection'
import { SimilarSkills } from './components/SimilarSkills'
import { ReportModal } from './components/ReportModal'
import { PurchaseButton } from './components/PurchaseButton'
import { FollowButton } from './components/FollowButton'
import { DiscussionSection } from './components/DiscussionSection'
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

interface PriceSectionProps {
  skillId: string
  price: number | null
  skillTitle: string
  authorId: string
  currentUserId: string | null
}

/** 가격 정보 & 구매 버튼 영역 (Client Component) */
function PriceSection({ skillId, price, skillTitle, authorId, currentUserId }: PriceSectionProps) {
  return (
    <div className="rounded-xl border border-outline-variant/20 bg-surface-container-low p-6">
      <div className="flex items-center justify-between mb-4">
        <h2 className="text-lg font-semibold text-on-surface">가격</h2>
        {price == null || price === 0 ? (
          <span className="text-xl font-bold text-secondary">무료</span>
        ) : (
          <span className="text-xl font-bold text-primary">
            ₩{price.toLocaleString('ko-KR')}
          </span>
        )}
      </div>
      <PurchaseButton
        skillId={skillId}
        price={price}
        skillTitle={skillTitle}
        authorId={authorId}
        currentUserId={currentUserId}
      />
    </div>
  )
}

interface InteractiveSectionProps {
  skillId: string
  avgRating: number
  reviewCount: number
  qualityScore: QualityScoreData | null
  price: number | null
  skillTitle: string
  authorId: string
}

function InteractiveSection({ skillId, avgRating, reviewCount, qualityScore, price, skillTitle, authorId }: InteractiveSectionProps) {
  const [user, setUser] = useState<UserProfile | null>(null)
  const [showReport, setShowReport] = useState(false)
  const [activeTab, setActiveTab] = useState<'reviews' | 'discussions'>('reviews')

  useEffect(() => {
    userApi.getMyProfile().then(setUser).catch(() => { /* 비로그인 상태 — 무시 */ })
  }, [])

  return (
    <>
      {/* 팔로우 버튼 */}
      <FollowButton
        creatorId={authorId}
        currentUserId={user?.id ?? null}
      />

      {/* 가격 & 구매 — user를 한 번만 fetch하여 전달 */}
      <PriceSection
        skillId={skillId}
        price={price}
        skillTitle={skillTitle}
        authorId={authorId}
        currentUserId={user?.id ?? null}
      />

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

      {/* 리뷰 / 토론 탭 */}
      <div>
        <div className="flex border-b border-outline-variant/20 mb-4">
          <button
            onClick={() => setActiveTab('reviews')}
            className={`px-4 py-2 text-sm font-medium border-b-2 transition-colors ${
              activeTab === 'reviews'
                ? 'border-primary text-primary'
                : 'border-transparent text-on-surface-variant hover:text-on-surface'
            }`}
          >
            리뷰 ({reviewCount})
          </button>
          <button
            onClick={() => setActiveTab('discussions')}
            className={`px-4 py-2 text-sm font-medium border-b-2 transition-colors ${
              activeTab === 'discussions'
                ? 'border-primary text-primary'
                : 'border-transparent text-on-surface-variant hover:text-on-surface'
            }`}
          >
            토론
          </button>
        </div>

        {activeTab === 'reviews' ? (
          <ReviewSection
            skillId={skillId}
            avgRating={avgRating}
            reviewCount={reviewCount}
            currentUserId={user?.id ?? null}
          />
        ) : (
          <DiscussionSection
            skillId={skillId}
            currentUserId={user?.id ?? null}
            skillAuthorId={authorId}
          />
        )}
      </div>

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

export { BackLink, Rating, PriceSection, InteractiveSection }
