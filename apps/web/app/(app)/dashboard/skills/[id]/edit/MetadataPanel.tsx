'use client'

import { useState, useEffect } from 'react'
import { Input, Textarea, Select, Button } from '@/components/ui'
import { categoryApi } from '@/lib/skill'
import { useEditor } from './EditorContext'
import type { MetadataFormState } from './types'

const LICENSE_OPTIONS = [
  { value: 'FREE_OPEN', label: '무료 공개' },
  { value: 'FREE_NO_MODIFY', label: '무료 (수정 불가)' },
  { value: 'FREE_NON_COMMERCIAL', label: '무료 (비상업용)' },
  { value: 'PAID_PERSONAL', label: '유료 (개인)' },
  { value: 'PAID_COMMERCIAL', label: '유료 (상업용)' },
  { value: 'CUSTOM', label: '커스텀' },
]

/** 메타데이터 편집 패널 */
export function MetadataPanel() {
  const { state, dispatch } = useEditor()
  const { metadataForm } = state

  const [categoryOptions, setCategoryOptions] = useState<{ value: string; label: string }[]>([])
  const [tagInput, setTagInput] = useState('')

  // 카테고리 목록 로드
  useEffect(() => {
    categoryApi.getAll().then((categories) => {
      setCategoryOptions(
        categories.map((c) => ({ value: c.id, label: c.name })),
      )
    }).catch(() => {
      // 카테고리 로드 실패 시 빈 목록 유지
    })
  }, [])

  function handleFieldChange(field: keyof MetadataFormState, value: string | string[]) {
    dispatch({ type: 'UPDATE_METADATA_FIELD', payload: { field, value } })
  }

  function handleAddTag() {
    const trimmed = tagInput.trim()
    if (trimmed && !metadataForm.tags.includes(trimmed)) {
      handleFieldChange('tags', [...metadataForm.tags, trimmed])
      setTagInput('')
    }
  }

  function handleRemoveTag(tag: string) {
    handleFieldChange('tags', metadataForm.tags.filter((t) => t !== tag))
  }

  return (
    <div className="space-y-4 p-4">
      <h3 className="text-sm font-semibold text-on-surface-variant uppercase tracking-wider">
        메타데이터
      </h3>

      <Input
        label="제목"
        value={metadataForm.title}
        onChange={(e) => handleFieldChange('title', e.target.value)}
        placeholder="스킬 이름"
      />

      <Textarea
        label="설명"
        value={metadataForm.description}
        onChange={(e) => handleFieldChange('description', e.target.value)}
        placeholder="스킬에 대한 간단한 설명"
        rows={3}
      />

      <Select
        label="카테고리"
        value={metadataForm.categoryId}
        onChange={(e) => handleFieldChange('categoryId', e.target.value)}
        options={categoryOptions}
        placeholder="카테고리 선택"
      />

      {/* 태그 (chips 패턴) */}
      <div className="space-y-1.5">
        <label className="block text-sm font-medium text-on-surface-variant">
          태그
        </label>
        {metadataForm.tags.length > 0 && (
          <div className="flex flex-wrap gap-1.5">
            {metadataForm.tags.map((tag) => (
              <span
                key={tag}
                className="inline-flex items-center gap-1 px-2 py-0.5 bg-primary-container/15 text-primary text-xs rounded-md"
              >
                {tag}
                <button
                  type="button"
                  onClick={() => handleRemoveTag(tag)}
                  className="text-primary/50 hover:text-primary"
                  aria-label={`${tag} 태그 제거`}
                >
                  x
                </button>
              </span>
            ))}
          </div>
        )}
        <div className="flex gap-2">
          <input
            type="text"
            value={tagInput}
            onChange={(e) => setTagInput(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') {
                e.preventDefault()
                handleAddTag()
              }
            }}
            placeholder="태그 입력 후 Enter"
            className="flex-1 px-3 py-2 bg-surface-container-lowest rounded-lg text-sm text-on-surface placeholder:text-outline border-b-2 border-outline-variant/30 focus:border-primary-container focus:outline-none"
          />
          <Button type="button" variant="secondary" size="sm" onClick={handleAddTag}>
            추가
          </Button>
        </div>
      </div>

      <Select
        label="라이선스"
        value={metadataForm.license}
        onChange={(e) => handleFieldChange('license', e.target.value)}
        options={LICENSE_OPTIONS}
        placeholder="라이선스 선택"
      />

      {/* 가격 입력 */}
      <Input
        label="가격 (원)"
        type="number"
        value={metadataForm.price}
        onChange={(e) => handleFieldChange('price', e.target.value)}
        placeholder="무료로 두려면 비워두세요"
        min={0}
      />

      {/* 미리보기 콘텐츠 */}
      <Textarea
        label="미리보기 콘텐츠"
        value={metadataForm.previewContent}
        onChange={(e) => handleFieldChange('previewContent', e.target.value)}
        placeholder="미구매 사용자에게 보여줄 내용"
        rows={4}
      />
    </div>
  )
}
