'use client'

import { useState, useEffect, use } from 'react'
import { useRouter } from 'next/navigation'
import { Badge, Button, Card, Modal, Select, Textarea } from '@/components/ui'
import { skillApi } from '@/lib/skill'
import { ApiError } from '@/lib/api'
import type { Skill, SkillVersion, BumpType } from '@aicrafthub/shared'

function formatDate(iso: string): string {
  const d = new Date(iso)
  const yyyy = d.getFullYear()
  const mm = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  return `${yyyy}.${mm}.${dd}`
}

const BUMP_OPTIONS = [
  { value: 'PATCH', label: 'PATCH - 버그 수정, 사소한 변경' },
  { value: 'MINOR', label: 'MINOR - 기능 추가, 하위 호환' },
  { value: 'MAJOR', label: 'MAJOR - 큰 변경, 하위 호환 깨짐' },
]

export default function VersionsPage({
  params,
}: {
  params: Promise<{ id: string }>
}) {
  const { id } = use(params)
  const router = useRouter()

  const [skill, setSkill] = useState<Skill | null>(null)
  const [versions, setVersions] = useState<SkillVersion[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')

  // 새 버전 모달 상태
  const [showModal, setShowModal] = useState(false)
  const [changelog, setChangelog] = useState('')
  const [bumpType, setBumpType] = useState<BumpType>('PATCH')
  const [isCreating, setIsCreating] = useState(false)
  const [createError, setCreateError] = useState('')

  useEffect(() => {
    async function fetchData() {
      setIsLoading(true)
      try {
        const [skillData, versionsData] = await Promise.all([
          skillApi.getForEdit(id),
          skillApi.getVersions(id),
        ])
        setSkill(skillData)
        setVersions(versionsData)
      } catch (err) {
        if (err instanceof ApiError) {
          setError(err.message)
        } else {
          setError('데이터를 불러오는 중 오류가 발생했습니다')
        }
      } finally {
        setIsLoading(false)
      }
    }

    fetchData()
  }, [id])

  async function handleCreateVersion() {
    setCreateError('')
    setIsCreating(true)

    try {
      await skillApi.createVersion(id, { changelog: changelog || undefined, bumpType })
      // 목록 갱신
      const [updatedSkill, updatedVersions] = await Promise.all([
        skillApi.getForEdit(id),
        skillApi.getVersions(id),
      ])
      setSkill(updatedSkill)
      setVersions(updatedVersions)
      setShowModal(false)
      setChangelog('')
      setBumpType('PATCH')
    } catch (err) {
      if (err instanceof ApiError) {
        setCreateError(err.message)
      } else {
        setCreateError('버전 생성 중 오류가 발생했습니다')
      }
    } finally {
      setIsCreating(false)
    }
  }

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
      </div>
    )
  }

  if (error) {
    return (
      <div className="max-w-3xl space-y-4">
        <p className="text-sm text-error">{error}</p>
        <Button variant="secondary" size="sm" onClick={() => router.back()}>
          돌아가기
        </Button>
      </div>
    )
  }

  return (
    <div className="max-w-3xl space-y-6">
      {/* Breadcrumb */}
      <nav className="flex items-center gap-2 text-sm text-on-surface-variant">
        <button
          onClick={() => router.push('/dashboard/skills')}
          className="hover:text-on-surface transition-colors"
        >
          내 스킬
        </button>
        <span>/</span>
        <button
          onClick={() => router.push(`/dashboard/skills/${id}/edit`)}
          className="hover:text-on-surface transition-colors"
        >
          {skill?.title ?? '스킬'}
        </button>
        <span>/</span>
        <span className="text-on-surface font-medium">버전 이력</span>
      </nav>

      {/* 헤더 */}
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-on-surface">버전 이력</h1>
        {skill?.status === 'DRAFT' && (
          <Button onClick={() => setShowModal(true)}>
            새 버전 만들기
          </Button>
        )}
      </div>

      {/* 현재 버전 정보 */}
      {skill && (
        <Card variant="outlined" className="flex items-center gap-4">
          <div>
            <p className="text-sm text-on-surface-variant">현재 버전</p>
            <p className="text-xl font-bold font-mono text-on-surface">{skill.version}</p>
          </div>
          <Badge
            variant={
              skill.status === 'PUBLISHED'
                ? 'success'
                : skill.status === 'ARCHIVED'
                  ? 'default'
                  : 'info'
            }
          >
            {skill.status}
          </Badge>
        </Card>
      )}

      {/* 버전 타임라인 */}
      {versions.length === 0 ? (
        <Card variant="outlined">
          <p className="text-center text-on-surface-variant py-8">
            아직 버전 이력이 없습니다. 첫 버전을 생성해 보세요.
          </p>
        </Card>
      ) : (
        <div className="relative">
          {/* 타임라인 세로선 */}
          <div className="absolute left-4 top-0 bottom-0 w-px bg-outline-variant/30" />

          <div className="space-y-0">
            {versions.map((ver, index) => (
              <div key={ver.id} className="relative flex gap-4 pl-4">
                {/* 타임라인 점 */}
                <div
                  className={`relative z-10 mt-5 w-2.5 h-2.5 rounded-full shrink-0 ${
                    index === 0
                      ? 'bg-primary ring-4 ring-primary/20'
                      : 'bg-outline-variant'
                  }`}
                />

                {/* 카드 */}
                <Card
                  variant="outlined"
                  className={`flex-1 mb-3 ${index === 0 ? 'border-primary/30' : ''}`}
                >
                  <div className="flex items-start justify-between gap-3">
                    <div className="space-y-1 min-w-0">
                      <div className="flex items-center gap-2">
                        <Badge variant={index === 0 ? 'info' : 'default'} size="sm">
                          v{ver.version}
                        </Badge>
                        {index === 0 && (
                          <span className="text-xs text-primary font-medium">최신</span>
                        )}
                      </div>
                      {ver.changelog && (
                        <p className="text-sm text-on-surface whitespace-pre-wrap">
                          {ver.changelog}
                        </p>
                      )}
                    </div>
                    <time className="text-xs text-on-surface-variant shrink-0 mt-1">
                      {formatDate(ver.createdAt)}
                    </time>
                  </div>
                </Card>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* 새 버전 모달 */}
      <Modal
        open={showModal}
        onClose={() => setShowModal(false)}
        title="새 버전 만들기"
      >
        <div className="space-y-4">
          <Select
            label="버전 유형"
            options={BUMP_OPTIONS}
            value={bumpType}
            onChange={(e) => setBumpType(e.target.value as BumpType)}
          />

          <Textarea
            label="변경 내역"
            rows={4}
            value={changelog}
            onChange={(e) => setChangelog(e.target.value)}
            placeholder="이번 버전에서 변경된 내용을 작성하세요..."
            hint="선택 사항입니다"
          />

          {createError && (
            <p className="text-sm text-error">{createError}</p>
          )}

          <div className="flex gap-3 justify-end">
            <Button variant="ghost" onClick={() => setShowModal(false)}>
              취소
            </Button>
            <Button onClick={handleCreateVersion} isLoading={isCreating}>
              생성
            </Button>
          </div>
        </div>
      </Modal>
    </div>
  )
}
