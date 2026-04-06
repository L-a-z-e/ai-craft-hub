'use client'

import { useState, useEffect, useCallback } from 'react'
import { Card } from '@/components/ui/Card'
import { Button } from '@/components/ui/Button'
import { reviewApi } from '@/lib/market'
import { ReviewCard } from './ReviewCard'
import { ReviewForm } from './ReviewForm'
import { StarRating } from '../../components/StarRating'
import type { SkillReview } from '@aicrafthub/shared'

interface ReviewSectionProps {
  skillId: string
  avgRating: number
  reviewCount: number
  currentUserId: string | null
}

export function ReviewSection({ skillId, avgRating, reviewCount, currentUserId }: ReviewSectionProps) {
  const [reviews, setReviews] = useState<SkillReview[]>([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [editingReviewId, setEditingReviewId] = useState<string | null>(null)
  const [showForm, setShowForm] = useState(false)

  useEffect(() => {
    let ignore = false
    reviewApi.getBySkillId(skillId, page).then((result) => {
      if (!ignore) {
        setReviews(result.items)
        setTotalPages(result.totalPages)
      }
    }).catch(() => {
      // 리뷰 로딩 실패 시 빈 상태 유지
    })
    return () => { ignore = true }
  }, [skillId, page])

  const refreshReviews = useCallback(async () => {
    try {
      const result = await reviewApi.getBySkillId(skillId, page)
      setReviews(result.items)
      setTotalPages(result.totalPages)
    } catch {
      // 리뷰 로딩 실패 시 빈 상태 유지
    }
  }, [skillId, page])

  const handleCreate = async (rating: number, comment: string) => {
    await reviewApi.create(skillId, { rating, comment: comment || undefined })
    setShowForm(false)
    refreshReviews()
  }

  const handleUpdate = async (reviewId: string, rating: number, comment: string) => {
    await reviewApi.update(skillId, reviewId, { rating, comment: comment || undefined })
    setEditingReviewId(null)
    refreshReviews()
  }

  const handleDelete = async (reviewId: string) => {
    if (!confirm('리뷰를 삭제하시겠습니까?')) return
    await reviewApi.delete(skillId, reviewId)
    refreshReviews()
  }

  const hasReviewed = reviews.some((r) => r.reviewerId === currentUserId)

  return (
    <Card variant="outlined" className="p-6">
      <div className="flex items-center justify-between mb-4">
        <div className="flex items-center gap-3">
          <h2 className="text-lg font-semibold text-on-surface">리뷰</h2>
          <div className="flex items-center gap-1.5">
            <StarRating value={Math.round(avgRating)} size="sm" readonly />
            <span className="text-sm font-mono text-on-surface-variant">
              {avgRating.toFixed(1)} ({reviewCount})
            </span>
          </div>
        </div>
        {currentUserId && !hasReviewed && !showForm && (
          <Button variant="secondary" size="sm" onClick={() => setShowForm(true)}>
            리뷰 작성
          </Button>
        )}
      </div>

      {showForm && (
        <div className="mb-6 p-4 bg-surface-container rounded-lg">
          <ReviewForm
            onSubmit={handleCreate}
            onCancel={() => setShowForm(false)}
          />
        </div>
      )}

      {reviews.length === 0 ? (
        <p className="text-sm text-on-surface-variant py-4">아직 리뷰가 없습니다</p>
      ) : (
        <div>
          {reviews.map((review) => (
            editingReviewId === review.id ? (
              <div key={review.id} className="py-4 border-b border-outline-variant/10">
                <ReviewForm
                  initialRating={review.rating}
                  initialComment={review.comment ?? ''}
                  onSubmit={(rating, comment) => handleUpdate(review.id, rating, comment)}
                  onCancel={() => setEditingReviewId(null)}
                  submitLabel="수정"
                />
              </div>
            ) : (
              <ReviewCard
                key={review.id}
                review={review}
                isOwner={review.reviewerId === currentUserId}
                onEdit={() => setEditingReviewId(review.id)}
                onDelete={() => handleDelete(review.id)}
              />
            )
          ))}

          {totalPages > 1 && (
            <div className="flex items-center justify-center gap-2 pt-4">
              <Button variant="ghost" size="sm" disabled={page === 0} onClick={() => setPage(page - 1)}>
                이전
              </Button>
              <span className="text-xs text-on-surface-variant font-mono">{page + 1} / {totalPages}</span>
              <Button variant="ghost" size="sm" disabled={page >= totalPages - 1} onClick={() => setPage(page + 1)}>
                다음
              </Button>
            </div>
          )}
        </div>
      )}
    </Card>
  )
}
