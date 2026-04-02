'use client'

import { useState, useEffect } from 'react'
import { Modal } from '@/components/ui/Modal'
import { Button } from '@/components/ui/Button'
import { Textarea } from '@/components/ui/Textarea'
import { reportApi } from '@/lib/market'
import type { ReportReason } from '@aicrafthub/shared'

const REASONS: { value: ReportReason; label: string }[] = [
  { value: 'SPAM', label: '스팸' },
  { value: 'INAPPROPRIATE', label: '부적절한 콘텐츠' },
  { value: 'COPYRIGHT', label: '저작권 침해' },
  { value: 'MISLEADING', label: '오해의 소지' },
  { value: 'OTHER', label: '기타' },
]

interface ReportModalProps {
  open: boolean
  onClose: () => void
  skillId: string
}

export function ReportModal({ open, onClose, skillId }: ReportModalProps) {
  const [reason, setReason] = useState<ReportReason | ''>('')
  const [description, setDescription] = useState('')
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [error, setError] = useState<string | null>(null)

  // 모달이 열릴 때 상태 초기화 (이전 입력/에러 잔류 방지)
  useEffect(() => {
    if (open) {
      setReason('')
      setDescription('')
      setError(null)
    }
  }, [open])

  const handleSubmit = async () => {
    if (!reason) {
      setError('신고 사유를 선택해주세요')
      return
    }
    setError(null)
    setIsSubmitting(true)
    try {
      await reportApi.create({ skillId, reason, description: description || undefined })
      setReason('')
      setDescription('')
      onClose()
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : '신고에 실패했습니다')
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <Modal open={open} onClose={onClose} title="스킬 신고">
      <div className="space-y-4">
        <div>
          <p className="text-sm font-medium text-on-surface mb-2">신고 사유</p>
          <div className="space-y-2">
            {REASONS.map((r) => (
              <label key={r.value} className="flex items-center gap-2 cursor-pointer">
                <input
                  type="radio"
                  name="reason"
                  value={r.value}
                  checked={reason === r.value}
                  onChange={() => setReason(r.value)}
                  className="accent-primary"
                />
                <span className="text-sm text-on-surface">{r.label}</span>
              </label>
            ))}
          </div>
        </div>

        <Textarea
          label="상세 설명 (선택)"
          value={description}
          onChange={(e) => setDescription(e.target.value)}
          placeholder="신고 사유를 자세히 설명해주세요"
        />

        {error && <p className="text-sm text-error">{error}</p>}

        <div className="flex items-center justify-end gap-2">
          <Button variant="ghost" size="sm" onClick={onClose}>취소</Button>
          <Button variant="danger" size="sm" isLoading={isSubmitting} onClick={handleSubmit}>
            신고하기
          </Button>
        </div>
      </div>
    </Modal>
  )
}
