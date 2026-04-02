'use client'

import { useState } from 'react'
import { Button } from '@/components/ui/Button'
import { Textarea } from '@/components/ui/Textarea'
import { StarRating } from '../../components/StarRating'

interface ReviewFormProps {
  initialRating?: number
  initialComment?: string
  onSubmit: (rating: number, comment: string) => Promise<void>
  onCancel?: () => void
  submitLabel?: string
}

export function ReviewForm({
  initialRating = 0,
  initialComment = '',
  onSubmit,
  onCancel,
  submitLabel = '리뷰 작성',
}: ReviewFormProps) {
  const [rating, setRating] = useState(initialRating)
  const [comment, setComment] = useState(initialComment)
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  const handleSubmit = async () => {
    if (rating === 0) {
      setError('평점을 선택해주세요')
      return
    }
    setError(null)
    setIsSubmitting(true)
    try {
      await onSubmit(rating, comment)
      setRating(0)
      setComment('')
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : '리뷰 작성에 실패했습니다')
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <div className="space-y-3">
      <div>
        <p className="text-sm font-medium text-on-surface mb-1">평점</p>
        <StarRating value={rating} onChange={setRating} size="lg" />
      </div>
      <Textarea
        label="코멘트 (선택)"
        value={comment}
        onChange={(e) => setComment(e.target.value)}
        placeholder="이 스킬에 대한 의견을 남겨주세요"
      />
      {error && <p className="text-sm text-error">{error}</p>}
      <div className="flex items-center gap-2">
        <Button variant="primary" size="sm" isLoading={isSubmitting} onClick={handleSubmit}>
          {submitLabel}
        </Button>
        {onCancel && (
          <Button variant="ghost" size="sm" onClick={onCancel}>취소</Button>
        )}
      </div>
    </div>
  )
}
