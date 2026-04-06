import { cache } from 'react'
import { notFound } from 'next/navigation'
import type { Metadata } from 'next'
import { Card } from '@/components/ui/Card'
import { Badge } from '@/components/ui/Badge'
import { serverFetch } from '@/lib/server-api'
import type { MarketSkillDetail } from '@aicrafthub/shared'
import { BackLink, Rating, InteractiveSection } from './SkillDetailClient'

export const revalidate = 300

const getSkillDetail = cache((id: string) =>
  serverFetch<MarketSkillDetail>(`/api/v1/market/skills/${id}`, 300),
)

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

export async function generateMetadata({ params }: SkillDetailPageProps): Promise<Metadata> {
  const { id } = await params
  const skill = await getSkillDetail(id)
  if (!skill) return { title: '스킬을 찾을 수 없습니다' }
  return {
    title: `${skill.title} — AI Craft Hub`,
    description: skill.description,
  }
}

export default async function SkillDetailPage({ params }: SkillDetailPageProps) {
  const { id } = await params
  const skill = await getSkillDetail(id)

  if (!skill) notFound()

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      {/* 헤더 */}
      <div>
        <BackLink />
        <h1 className="text-2xl font-bold text-on-surface">{skill.title}</h1>
        <div className="flex items-center gap-3 mt-2">
          <Rating value={skill.avgRating} />
          <span className="text-sm font-mono text-on-surface-variant">
            {skill.avgRating.toFixed(1)} ({skill.reviewCount} 리뷰)
          </span>
          <span className="text-sm text-on-surface-variant">
            {skill.downloadCount.toLocaleString()} 다운로드
          </span>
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

      {/* Client 인터랙티브 영역 */}
      <InteractiveSection
        skillId={skill.id}
        avgRating={skill.avgRating}
        reviewCount={skill.reviewCount}
        qualityScore={skill.qualityScore ?? null}
        price={skill.price}
        skillTitle={skill.title}
        authorId={skill.authorId}
      />
    </div>
  )
}
