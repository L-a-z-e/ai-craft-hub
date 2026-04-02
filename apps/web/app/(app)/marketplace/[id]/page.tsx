// TODO: RSC 전환 — 스킬 상세 데이터를 서버에서 fetch하고 상호작용 요소만 Client Component로 분리
'use client'

import { use, useState, useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { Card } from '@/components/ui/Card'
import { Badge } from '@/components/ui/Badge'
import { Button } from '@/components/ui/Button'
import { StarRating } from '../components/StarRating'
import { QualityScoreCard } from './components/QualityScoreCard'
import { ReviewSection } from './components/ReviewSection'
import { SimilarSkills } from './components/SimilarSkills'
import { ReportModal } from './components/ReportModal'
import { marketApi } from '@/lib/market'
import { userApi } from '@/lib/auth'
import { ApiError } from '@/lib/api'
import type { MarketSkillDetail, UserProfile } from '@aicrafthub/shared'

const LICENSE_LABEL: Record<string, string> = {
  FREE_OPEN: '무료 (오픈)',
  FREE_NO_MODIFY: '무료 (수정불가)',
  FREE_NON_COMMERCIAL: '무료 (비상업)',
  PAID_PERSONAL: '유료 (개인)',
  PAID_COMMERCIAL: '유료 (상업)',
  CUSTOM: '커스텀',
}

interface SkillDetailPageProps {
  params: Promise<{ id: string }>
}

export default function SkillDetailPage({ params }: SkillDetailPageProps) {
  const { id } = use(params)
  const router = useRouter()
  const [skill, setSkill] = useState<MarketSkillDetail | null>(null)
  const [user, setUser] = useState<UserProfile | null>(null)
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [showReport, setShowReport] = useState(false)

  useEffect(() => {
    marketApi.getById(id)
      .then(setSkill)
      .catch((err: unknown) => {
        setError(err instanceof ApiError ? err.message : '스킬을 불러올 수 없습니다')
      })
      .finally(() => setIsLoading(false))
  }, [id])

  useEffect(() => {
    userApi.getMyProfile().then(setUser).catch(() => { /* 비로그인 상태 */ })
  }, [])

  if (isLoading) {
    return (
      <div className="flex items-center justify-center py-20">
        <div className="w-8 h-8 border-2 border-primary-container border-t-transparent rounded-full animate-spin" />
      </div>
    )
  }

  if (error || !skill) {
    return (
      <div className="max-w-4xl mx-auto">
        <Card variant="outlined" className="p-8 text-center">
          <p className="text-on-surface-variant">{error ?? '스킬을 찾을 수 없습니다'}</p>
          <Button variant="ghost" size="sm" className="mt-4" onClick={() => router.push('/marketplace')}>
            마켓으로 돌아가기
          </Button>
        </Card>
      </div>
    )
  }

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* 헤더 */}
      <div className="flex items-start justify-between">
        <div>
          <div className="flex items-center gap-2 mb-1">
            <button onClick={() => router.push('/marketplace')} className="text-sm text-on-surface-variant hover:text-primary">
              &larr; 마켓
            </button>
          </div>
          <h1 className="text-2xl font-bold text-on-surface">{skill.title}</h1>
          <div className="flex items-center gap-3 mt-2">
            <StarRating value={Math.round(skill.avgRating)} size="md" readonly />
            <span className="text-sm font-mono text-on-surface-variant">
              {skill.avgRating.toFixed(1)} ({skill.reviewCount} 리뷰)
            </span>
            <span className="text-sm text-on-surface-variant">
              {skill.downloadCount.toLocaleString()} 다운로드
            </span>
          </div>
        </div>
        <div className="flex items-center gap-2">
          {user && (
            <Button variant="ghost" size="sm" onClick={() => setShowReport(true)}>
              신고
            </Button>
          )}
        </div>
      </div>

      {/* 메타 정보 */}
      <Card variant="outlined" className="p-6">
        <div className="grid grid-cols-2 md:grid-cols-4 gap-4 text-sm">
          <div>
            <p className="text-on-surface-variant">작성자</p>
            <p className="font-medium text-on-surface">{skill.authorNickname ?? '-'}</p>
          </div>
          <div>
            <p className="text-on-surface-variant">카테고리</p>
            <p className="font-medium text-on-surface">{skill.categoryName ?? '-'}</p>
          </div>
          <div>
            <p className="text-on-surface-variant">버전</p>
            <p className="font-medium text-on-surface font-mono">v{skill.version}</p>
          </div>
          <div>
            <p className="text-on-surface-variant">라이선스</p>
            <Badge variant="info" size="sm">{LICENSE_LABEL[skill.license] ?? skill.license}</Badge>
          </div>
        </div>
        {skill.tags.length > 0 && (
          <div className="mt-4 flex flex-wrap gap-2">
            {skill.tags.map((tag) => (
              <Badge key={tag} variant="default" size="sm">{tag}</Badge>
            ))}
          </div>
        )}
      </Card>

      {/* 설명 */}
      <Card variant="outlined" className="p-6">
        <h2 className="text-lg font-semibold text-on-surface mb-3">설명</h2>
        <p className="text-sm text-on-surface-variant whitespace-pre-wrap">{skill.description}</p>
      </Card>

      {/* SKILL.md 미리보기 */}
      {skill.skillMd && (
        <Card variant="outlined" className="p-6">
          <h2 className="text-lg font-semibold text-on-surface mb-3">SKILL.md</h2>
          <pre className="text-sm text-on-surface-variant whitespace-pre-wrap font-mono bg-surface-container-lowest rounded-lg p-4 overflow-x-auto">
            {skill.skillMd}
          </pre>
        </Card>
      )}

      {/* AI 품질 점수 */}
      {skill.qualityScore && (
        <QualityScoreCard qualityScore={skill.qualityScore} />
      )}

      {/* 리뷰 섹션 */}
      <ReviewSection
        skillId={skill.id}
        avgRating={skill.avgRating}
        reviewCount={skill.reviewCount}
        currentUserId={user?.id ?? null}
      />

      {/* 유사 스킬 추천 */}
      <SimilarSkills skillId={skill.id} />

      {/* 신고 모달 */}
      <ReportModal
        open={showReport}
        onClose={() => setShowReport(false)}
        skillId={skill.id}
      />
    </div>
  )
}
