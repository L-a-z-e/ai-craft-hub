'use client'

import { use, useState, useEffect } from 'react'
import { useRouter } from 'next/navigation'
import { Button, Card, Badge } from '@/components/ui'
import { skillApi, componentApi } from '@/lib/skill'
import { ApiError } from '@/lib/api'
import type { Skill, SkillComponent } from '@aicrafthub/shared'

const STATUS_BADGE: Record<string, { label: string; variant: 'default' | 'success' | 'warning' | 'info' }> = {
  DRAFT: { label: '초안', variant: 'default' },
  PUBLISHED: { label: '게시됨', variant: 'success' },
  ARCHIVED: { label: '보관됨', variant: 'warning' },
}

const COMPONENT_TYPE_LABEL: Record<string, { label: string; variant: 'info' | 'success' | 'warning' | 'default' }> = {
  PROMPT: { label: 'Prompt', variant: 'info' },
  CONTEXT: { label: 'Context', variant: 'success' },
  TOOL: { label: 'Tool', variant: 'warning' },
  OUTPUT: { label: 'Output', variant: 'default' },
}

const LICENSE_LABELS: Record<string, string> = {
  FREE_OPEN: '무료 공개',
  FREE_NO_MODIFY: '무료 (수정 불가)',
  FREE_NON_COMMERCIAL: '무료 (비상업용)',
  PAID_PERSONAL: '유료 (개인)',
  PAID_COMMERCIAL: '유료 (상업용)',
  CUSTOM: '커스텀',
}

function formatDate(dateStr: string): string {
  const d = new Date(dateStr)
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}.${m}.${day}`
}

interface SkillDetailPageProps {
  params: Promise<{ id: string }>
}

export default function SkillDetailPage({ params }: SkillDetailPageProps) {
  const { id } = use(params)
  const router = useRouter()

  const [skill, setSkill] = useState<Skill | null>(null)
  const [components, setComponents] = useState<SkillComponent[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [actionLoading, setActionLoading] = useState('')

  useEffect(() => {
    async function fetchData() {
      setIsLoading(true)
      setError('')
      try {
        const [skillData, componentData] = await Promise.all([
          skillApi.getForEdit(id),
          componentApi.getAll(id).catch(() => []),
        ])
        setSkill(skillData)
        setComponents(componentData)
      } catch (err) {
        if (err instanceof ApiError) {
          setError(err.message)
        } else {
          setError('스킬 정보를 불러오는 중 오류가 발생했습니다')
        }
      } finally {
        setIsLoading(false)
      }
    }
    fetchData()
  }, [id])

  async function handlePublish() {
    if (!skill) return
    setActionLoading('publish')
    try {
      const updated = await skillApi.publish(id)
      setSkill(updated)
    } catch (err) {
      setError(err instanceof ApiError ? err.message : '게시 중 오류가 발생했습니다')
    } finally {
      setActionLoading('')
    }
  }

  async function handleArchive() {
    if (!skill) return
    setActionLoading('archive')
    try {
      const updated = await skillApi.archive(id)
      setSkill(updated)
    } catch (err) {
      setError(err instanceof ApiError ? err.message : '보관 중 오류가 발생했습니다')
    } finally {
      setActionLoading('')
    }
  }

  async function handleExport() {
    if (!skill) return
    setActionLoading('export')
    try {
      const exported = await skillApi.exportSkillMd(id)
      const blob = new Blob([exported.content], { type: 'text/markdown' })
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = exported.fileName
      document.body.appendChild(a)
      a.click()
      document.body.removeChild(a)
      URL.revokeObjectURL(url)
    } catch (err) {
      setError(err instanceof ApiError ? err.message : 'Export 중 오류가 발생했습니다')
    } finally {
      setActionLoading('')
    }
  }

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
      </div>
    )
  }

  if (error && !skill) {
    return (
      <div className="max-w-4xl">
        <div className="rounded-lg bg-error/10 p-4 text-error text-sm">
          {error}
          <button onClick={() => router.push('/dashboard/skills')} className="ml-3 underline">
            목록으로 돌아가기
          </button>
        </div>
      </div>
    )
  }

  if (!skill) return null

  const badge = STATUS_BADGE[skill.status] ?? STATUS_BADGE.DRAFT

  return (
    <div className="max-w-4xl space-y-6">
      {/* Breadcrumb */}
      <nav className="flex items-center gap-2 text-sm text-on-surface-variant">
        <button
          onClick={() => router.push('/dashboard/skills')}
          className="hover:text-on-surface transition-colors"
        >
          내 스킬
        </button>
        <span>/</span>
        <span className="text-on-surface">{skill.title}</span>
      </nav>

      {/* 헤더 + 액션 */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <h1 className="text-2xl font-bold">{skill.title}</h1>

        <div className="flex flex-wrap items-center gap-2">
          <Button
            variant="secondary"
            size="sm"
            onClick={() => router.push(`/dashboard/skills/${id}/edit`)}
          >
            편집
          </Button>

          {skill.status === 'DRAFT' && (
            <Button
              size="sm"
              onClick={handlePublish}
              isLoading={actionLoading === 'publish'}
            >
              게시
            </Button>
          )}

          {skill.status === 'PUBLISHED' && (
            <Button
              variant="secondary"
              size="sm"
              onClick={handleArchive}
              isLoading={actionLoading === 'archive'}
            >
              보관
            </Button>
          )}

          <Button
            variant="ghost"
            size="sm"
            onClick={handleExport}
            isLoading={actionLoading === 'export'}
          >
            Export
          </Button>

          <Button
            variant="ghost"
            size="sm"
            onClick={() => router.push(`/dashboard/skills/${id}/versions`)}
          >
            버전 이력
          </Button>
        </div>
      </div>

      {/* 인라인 에러 (액션 실패 시) */}
      {error && (
        <div className="rounded-lg bg-error/10 p-3 text-error text-sm">
          {error}
        </div>
      )}

      {/* 메타데이터 */}
      <Card variant="outlined">
        <div className="flex flex-wrap items-center gap-3">
          <Badge variant={badge.variant}>{badge.label}</Badge>
          <span className="text-sm text-on-surface-variant font-mono">v{skill.version}</span>
          <span className="text-sm text-on-surface-variant">
            {LICENSE_LABELS[skill.license] ?? skill.license}
          </span>
        </div>

        {skill.description && (
          <p className="mt-3 text-sm text-on-surface-variant">{skill.description}</p>
        )}

        {skill.tags.length > 0 && (
          <div className="mt-3 flex flex-wrap gap-1.5">
            {skill.tags.map((tag) => (
              <span
                key={tag}
                className="px-2 py-0.5 text-xs bg-primary-container/15 text-primary rounded-md"
              >
                {tag}
              </span>
            ))}
          </div>
        )}

        <div className="mt-4 flex flex-wrap gap-6 text-xs text-on-surface-variant">
          <span>생성: {formatDate(skill.createdAt)}</span>
          <span>수정: {formatDate(skill.updatedAt)}</span>
          {skill.avgRating > 0 && <span>평점: {skill.avgRating.toFixed(1)}</span>}
          {skill.reviewCount > 0 && <span>리뷰: {skill.reviewCount}</span>}
          {skill.downloadCount > 0 && <span>다운로드: {skill.downloadCount.toLocaleString()}</span>}
        </div>
      </Card>

      {/* 컴포넌트 목록 */}
      <div className="space-y-3">
        <h2 className="text-lg font-semibold">컴포넌트</h2>

        {components.length === 0 && (
          <p className="text-sm text-on-surface-variant py-4">
            아직 컴포넌트가 없습니다. 편집 페이지에서 컴포넌트를 추가하세요.
          </p>
        )}

        {components
          .sort((a, b) => a.orderIndex - b.orderIndex)
          .map((comp) => {
            const typeInfo = COMPONENT_TYPE_LABEL[comp.type] ?? COMPONENT_TYPE_LABEL.OUTPUT
            return (
              <Card key={comp.id} variant="outlined" className="p-4">
                <div className="flex items-center gap-2 mb-2">
                  <Badge variant={typeInfo.variant} size="sm">{typeInfo.label}</Badge>
                  <span className="text-xs text-on-surface-variant">#{comp.orderIndex + 1}</span>
                </div>
                <pre className="text-sm text-on-surface-variant whitespace-pre-wrap font-mono bg-surface-container-lowest rounded-lg p-3 overflow-x-auto">
                  {comp.content}
                </pre>
              </Card>
            )
          })}
      </div>
    </div>
  )
}
