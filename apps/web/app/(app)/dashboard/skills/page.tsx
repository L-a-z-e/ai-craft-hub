'use client'

import { Suspense, useState, useEffect, useCallback } from 'react'
import { useSearchParams, useRouter } from 'next/navigation'
import { Button, Tabs, EmptyState } from '@/components/ui'
import { skillApi } from '@/lib/skill'
import { ApiError } from '@/lib/api'
import type { SkillSummary } from '@aicrafthub/shared'
import { SkillCard } from './components/SkillCard'
import { TemplateSelectModal } from './components/TemplateSelectModal'

const STATUS_TABS = [
  { key: 'ALL', label: '전체' },
  { key: 'DRAFT', label: '초안' },
  { key: 'PUBLISHED', label: '게시됨' },
  { key: 'ARCHIVED', label: '보관됨' },
]

export default function SkillsPage() {
  return (
    <Suspense fallback={
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
      </div>
    }>
      <SkillsPageContent />
    </Suspense>
  )
}

function SkillsPageContent() {
  const searchParams = useSearchParams()
  const router = useRouter()
  const [skills, setSkills] = useState<SkillSummary[]>([])
  const [statusFilter, setStatusFilter] = useState<string>('ALL')
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [showTemplateModal, setShowTemplateModal] = useState(false)

  // URL 쿼리 파라미터로 모달 자동 오픈
  useEffect(() => {
    if (searchParams.get('create') === 'true') {
      setShowTemplateModal(true)
    }
  }, [searchParams])

  const fetchSkills = useCallback(async (status: string) => {
    setIsLoading(true)
    setError('')
    try {
      const result = await skillApi.getMySkills({
        status: status === 'ALL' ? undefined : status,
      })
      setSkills(result.items)
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message)
      } else {
        setError('스킬 목록을 불러오는 중 오류가 발생했습니다')
      }
    } finally {
      setIsLoading(false)
    }
  }, [])

  useEffect(() => {
    fetchSkills(statusFilter)
  }, [statusFilter, fetchSkills])

  function handleTabChange(key: string) {
    setStatusFilter(key)
  }

  return (
    <div className="max-w-5xl space-y-6">
      {/* 헤더 */}
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold">내 스킬</h1>
        <Button onClick={() => setShowTemplateModal(true)}>
          새 스킬 만들기
        </Button>
      </div>

      {/* 상태 필터 탭 */}
      <Tabs
        tabs={STATUS_TABS}
        activeTab={statusFilter}
        onTabChange={handleTabChange}
      />

      {/* 에러 */}
      {error && (
        <div className="rounded-lg bg-error/10 p-4 text-error text-sm">
          {error}
          <button
            onClick={() => fetchSkills(statusFilter)}
            className="ml-3 underline"
          >
            다시 시도
          </button>
        </div>
      )}

      {/* 로딩 */}
      {isLoading && (
        <div className="flex items-center justify-center h-64">
          <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
        </div>
      )}

      {/* 콘텐츠 */}
      {!isLoading && !error && skills.length === 0 && (
        <EmptyState
          icon={
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.5">
              <path d="M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z" />
              <path d="M14 2v6h6M12 18v-6M9 15h6" />
            </svg>
          }
          title="아직 스킬이 없습니다"
          description="새 스킬을 만들어 AI 활용 체계를 구축해 보세요."
          action={
            <Button onClick={() => setShowTemplateModal(true)}>
              첫 스킬 만들기
            </Button>
          }
        />
      )}

      {!isLoading && !error && skills.length > 0 && (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {skills.map((skill) => (
            <SkillCard key={skill.id} skill={skill} />
          ))}
        </div>
      )}

      {/* 템플릿 선택 모달 */}
      <TemplateSelectModal
        open={showTemplateModal}
        onClose={() => {
          setShowTemplateModal(false)
          // URL에서 create 쿼리 파라미터 제거
          if (searchParams.get('create')) {
            router.replace('/dashboard/skills', { scroll: false })
          }
        }}
      />
    </div>
  )
}
