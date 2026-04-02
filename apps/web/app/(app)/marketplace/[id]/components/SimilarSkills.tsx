'use client'

import { useState, useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { Card } from '@/components/ui/Card'
import { Badge } from '@/components/ui/Badge'
import { StarRating } from '../../components/StarRating'
import { marketApi } from '@/lib/market'
import type { SimilarSkill } from '@aicrafthub/shared'

interface SimilarSkillsProps {
  skillId: string
}

export function SimilarSkills({ skillId }: SimilarSkillsProps) {
  const router = useRouter()
  const [skills, setSkills] = useState<SimilarSkill[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [hasError, setHasError] = useState(false)

  useEffect(() => {
    marketApi.getSimilar(skillId, 6)
      .then(setSkills)
      .catch(() => setHasError(true))
      .finally(() => setIsLoading(false))
  }, [skillId])

  if (isLoading) {
    return (
      <div className="space-y-3">
        <h3 className="text-lg font-semibold text-on-surface">유사한 스킬</h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {[1, 2, 3].map((i) => (
            <div key={i} className="h-32 bg-surface-variant/20 rounded-xl animate-pulse" />
          ))}
        </div>
      </div>
    )
  }

  if (hasError || skills.length === 0) return null

  return (
    <div className="space-y-3">
      <h3 className="text-lg font-semibold text-on-surface">유사한 스킬</h3>
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        {skills.map((skill) => (
          <Card
            key={skill.id}
            className="cursor-pointer hover:shadow-md transition-shadow"
            onClick={() => router.push(`/marketplace/${skill.id}`)}
          >
            <div className="p-4">
              <h4 className="font-medium text-on-surface line-clamp-1 mb-1">{skill.title}</h4>
              <p className="text-sm text-on-surface-variant line-clamp-2 mb-2">{skill.description}</p>
              <div className="flex items-center gap-2 text-xs text-on-surface-variant">
                <StarRating value={skill.avgRating} size="sm" readonly />
                <span>{skill.avgRating.toFixed(1)}</span>
                {skill.categoryName && (
                  <Badge variant="info" size="sm">{skill.categoryName}</Badge>
                )}
              </div>
              <div className="mt-2 text-xs text-on-surface-variant/60">
                유사도 {Math.round(skill.similarity * 100)}%
              </div>
            </div>
          </Card>
        ))}
      </div>
    </div>
  )
}
