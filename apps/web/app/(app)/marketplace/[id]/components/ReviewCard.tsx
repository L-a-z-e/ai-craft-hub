'use client'

import { StarRating } from '../../components/StarRating'
import type { SkillReview } from '@aicrafthub/shared'

function formatDate(dateStr: string): string {
  return new Date(dateStr).toLocaleDateString('ko-KR', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
  })
}

interface ReviewCardProps {
  review: SkillReview
  isOwner: boolean
  onEdit: () => void
  onDelete: () => void
}

export function ReviewCard({ review, isOwner, onEdit, onDelete }: ReviewCardProps) {
  return (
    <div className="py-4 border-b border-outline-variant/10 last:border-b-0">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-3">
          <div className="w-8 h-8 rounded-full bg-primary-container/30 flex items-center justify-center text-sm font-medium text-primary">
            {review.reviewerNickname?.charAt(0)?.toUpperCase() ?? '?'}
          </div>
          <div>
            <p className="text-sm font-medium text-on-surface">
              {review.reviewerNickname ?? '익명'}
            </p>
            <p className="text-xs text-on-surface-variant">{formatDate(review.createdAt)}</p>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <StarRating value={review.rating} size="sm" readonly />
          {isOwner && (
            <div className="flex items-center gap-1 ml-2">
              <button onClick={onEdit} className="text-xs text-primary hover:underline">수정</button>
              <button onClick={onDelete} className="text-xs text-error hover:underline">삭제</button>
            </div>
          )}
        </div>
      </div>
      {review.comment && (
        <p className="mt-2 text-sm text-on-surface-variant ml-11">{review.comment}</p>
      )}
    </div>
  )
}
