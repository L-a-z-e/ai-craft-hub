'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'
import { Modal, Card } from '@/components/ui'
import { skillApi } from '@/lib/skill'
import { ApiError } from '@/lib/api'

interface TemplateSelectModalProps {
  open: boolean
  onClose: () => void
}

const TEMPLATES = [
  {
    key: 'PROMPT_ENGINEERING',
    title: 'Prompt Engineering',
    description: '프롬프트 설계 및 최적화를 위한 기본 템플릿',
    icon: (
      <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
        <path d="M12 20h9M16.5 3.5a2.121 2.121 0 013 3L7 19l-4 1 1-4L16.5 3.5z" />
      </svg>
    ),
  },
  {
    key: 'CONTEXT_BUILDER',
    title: 'Context Builder',
    description: '컨텍스트 구성 및 관리를 위한 기본 템플릿',
    icon: (
      <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
        <path d="M4 6h16M4 12h16M4 18h10" />
      </svg>
    ),
  },
  {
    key: 'TOOL_INTEGRATION',
    title: 'Tool Integration',
    description: '외부 도구 연동을 위한 기본 템플릿',
    icon: (
      <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
        <path d="M14.7 6.3a1 1 0 000 1.4l1.6 1.6a1 1 0 001.4 0l3.77-3.77a6 6 0 01-7.94 7.94l-6.91 6.91a2.12 2.12 0 01-3-3l6.91-6.91a6 6 0 017.94-7.94l-3.76 3.76z" />
      </svg>
    ),
  },
  {
    key: 'CODE_REVIEW',
    title: 'Code Review',
    description: '코드 리뷰 자동화를 위한 템플릿',
    icon: (
      <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
        <path d="M9 12l2 2 4-4" />
        <path d="M16 3H5a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2V8l-5-5z" />
      </svg>
    ),
  },
  {
    key: 'DATA_ANALYSIS',
    title: 'Data Analysis',
    description: '데이터 분석 및 인사이트 생성 템플릿',
    icon: (
      <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
        <path d="M3 20V9m5 11V4m5 16v-7m5 7V10" />
      </svg>
    ),
  },
  {
    key: 'WRITING_ASSISTANT',
    title: 'Writing Assistant',
    description: '글쓰기 도우미 템플릿',
    icon: (
      <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
        <path d="M17 3a2.83 2.83 0 114 4L7.5 20.5 2 22l1.5-5.5L17 3z" />
      </svg>
    ),
  },
  {
    key: 'API_INTEGRATION',
    title: 'API Integration',
    description: 'API 연동 + 도구 사용 템플릿',
    icon: (
      <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
        <path d="M4 12h8m-4-4v8" />
        <circle cx="18" cy="6" r="3" />
        <circle cx="18" cy="18" r="3" />
        <path d="M12 12h3.5a2.5 2.5 0 010 5H12" />
      </svg>
    ),
  },
  {
    key: 'EDUCATION',
    title: 'Education',
    description: '학습/교육용 스킬 템플릿',
    icon: (
      <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
        <path d="M2 3h6a4 4 0 014 4v14a3 3 0 00-3-3H2V3z" />
        <path d="M22 3h-6a4 4 0 00-4 4v14a3 3 0 013-3h7V3z" />
      </svg>
    ),
  },
  {
    key: 'BLANK',
    title: 'Blank',
    description: '빈 스킬에서 자유롭게 시작',
    icon: (
      <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
        <rect x="3" y="3" width="18" height="18" rx="2" />
        <path d="M12 8v8M8 12h8" />
      </svg>
    ),
  },
]

export function TemplateSelectModal({ open, onClose }: TemplateSelectModalProps) {
  const router = useRouter()
  const [isCreating, setIsCreating] = useState(false)
  const [error, setError] = useState('')

  async function handleSelect(templateKey: string) {
    setError('')
    setIsCreating(true)

    try {
      const newSkill = await skillApi.create({
        title: '새 스킬',
        description: templateKey === 'BLANK'
          ? '새로운 스킬입니다.'
          : `${TEMPLATES.find((t) => t.key === templateKey)?.title} 기반 스킬`,
        license: 'FREE_OPEN',
        templateType: templateKey,
      })
      router.push(`/dashboard/skills/${newSkill.id}/edit`)
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message)
      } else {
        setError('스킬 생성 중 오류가 발생했습니다')
      }
      setIsCreating(false)
    }
  }

  return (
    <Modal open={open} onClose={onClose} title="템플릿 선택" className="max-w-2xl">
      <p className="text-sm text-on-surface-variant mb-4">
        시작할 템플릿을 선택하세요.
      </p>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-3">
        {TEMPLATES.map((tpl) => (
          <Card
            key={tpl.key}
            variant="outlined"
            className={`cursor-pointer hover:border-primary/40 hover:brightness-110 transition-all duration-200 ${
              isCreating ? 'opacity-50 pointer-events-none' : ''
            }`}
            onClick={() => handleSelect(tpl.key)}
            role="button"
            tabIndex={0}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault()
                handleSelect(tpl.key)
              }
            }}
          >
            <div className="text-primary mb-3">{tpl.icon}</div>
            <h3 className="font-semibold text-on-surface text-sm">{tpl.title}</h3>
            <p className="mt-1 text-xs text-on-surface-variant">{tpl.description}</p>
          </Card>
        ))}
      </div>

      {error && (
        <p className="mt-4 text-sm text-error">{error}</p>
      )}

      {isCreating && (
        <div className="mt-4 flex items-center gap-2 text-sm text-on-surface-variant">
          <div className="animate-spin h-4 w-4 border-2 border-primary border-t-transparent rounded-full" />
          스킬을 생성하고 있습니다...
        </div>
      )}
    </Modal>
  )
}
