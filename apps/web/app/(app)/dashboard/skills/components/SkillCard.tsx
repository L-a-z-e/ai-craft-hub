'use client'

import { useRouter } from 'next/navigation'
import { Card, Badge } from '@/components/ui'
import type { SkillSummary } from '@aicrafthub/shared'

const STATUS_BADGE: Record<string, { label: string; variant: 'default' | 'success' | 'warning' | 'info' }> = {
  DRAFT: { label: '초안', variant: 'default' },
  PUBLISHED: { label: '게시됨', variant: 'success' },
  ARCHIVED: { label: '보관됨', variant: 'warning' },
}

function formatDate(dateStr: string): string {
  const d = new Date(dateStr)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}.${m}.${day}`
}

interface SkillCardProps {
  skill: SkillSummary
}

export function SkillCard({ skill }: SkillCardProps) {
  const router = useRouter()
  const badge = STATUS_BADGE[skill.status] ?? STATUS_BADGE.DRAFT

  return (
    <Card
      variant="outlined"
      className="cursor-pointer hover:brightness-110 transition-all duration-200"
      onClick={() => router.push(`/dashboard/skills/${skill.id}`)}
      role="link"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault()
          router.push(`/dashboard/skills/${skill.id}`)
        }
      }}
    >
      <h3 className="font-semibold text-on-surface truncate">{skill.title}</h3>
      <p className="mt-1 text-sm text-on-surface-variant line-clamp-2">
        {skill.description}
      </p>

      <div className="mt-4 flex items-center justify-between">
        <div className="flex items-center gap-2">
          <Badge variant={badge.variant} size="sm">{badge.label}</Badge>
          <span className="text-xs text-on-surface-variant font-mono">v{skill.version}</span>
        </div>
        <span className="text-xs text-on-surface-variant">{formatDate(skill.updatedAt)}</span>
      </div>
    </Card>
  )
}
