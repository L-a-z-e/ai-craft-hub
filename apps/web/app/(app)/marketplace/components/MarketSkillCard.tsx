'use client'

import { useRouter } from 'next/navigation'
import { Card } from '@/components/ui/Card'
import { Badge } from '@/components/ui/Badge'
import { StarRating } from './StarRating'
import type { MarketSkill } from '@aicrafthub/shared'

const LICENSE_LABEL: Record<string, string> = {
  FREE_OPEN: '무료',
  FREE_NO_MODIFY: '무료 (수정불가)',
  FREE_NON_COMMERCIAL: '무료 (비상업)',
  PAID_PERSONAL: '유료 (개인)',
  PAID_COMMERCIAL: '유료 (상업)',
  CUSTOM: '커스텀',
}

/** 가격을 한국 원화 형식으로 포맷 */
function formatPrice(price: number | null): string {
  if (price == null || price === 0) return '무료'
  return `₩${price.toLocaleString('ko-KR')}`
}

export function MarketSkillCard({ skill }: { skill: MarketSkill }) {
  const router = useRouter()

  return (
    <Card
      variant="outlined"
      className="cursor-pointer hover:brightness-110 transition-all duration-200"
      onClick={() => router.push(`/marketplace/${skill.id}`)}
      role="link"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault()
          router.push(`/marketplace/${skill.id}`)
        }
      }}
    >
      <div className="flex items-start justify-between gap-2">
        <h3 className="font-semibold text-on-surface truncate flex-1">{skill.title}</h3>
        <div className="flex items-center gap-1.5 shrink-0">
          {skill.price == null || skill.price === 0 ? (
            <Badge variant="success" size="sm">무료</Badge>
          ) : (
            <span className="text-sm font-semibold text-primary">
              {formatPrice(skill.price)}
            </span>
          )}
          <Badge variant="info" size="sm">{LICENSE_LABEL[skill.license] ?? skill.license}</Badge>
        </div>
      </div>

      <p className="mt-1 text-sm text-on-surface-variant line-clamp-2">
        {skill.description}
      </p>

      <div className="mt-3 flex items-center gap-2">
        <StarRating value={Math.round(skill.avgRating)} size="sm" readonly />
        <span className="text-sm text-on-surface-variant font-mono">
          {skill.avgRating.toFixed(1)}
        </span>
        <span className="text-xs text-on-surface-variant">
          ({skill.reviewCount})
        </span>
      </div>

      <div className="mt-3 flex items-center justify-between text-xs text-on-surface-variant">
        <div className="flex items-center gap-3">
          {skill.categoryName && (
            <Badge variant="default" size="sm">{skill.categoryName}</Badge>
          )}
          <span className="font-mono">v{skill.version}</span>
        </div>
        <span>{skill.downloadCount.toLocaleString()} 다운로드</span>
      </div>

      {skill.authorNickname && (
        <p className="mt-2 text-xs text-on-surface-variant">
          by {skill.authorNickname}
        </p>
      )}
    </Card>
  )
}
