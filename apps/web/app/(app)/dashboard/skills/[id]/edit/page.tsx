'use client'

import { use, useState, useEffect, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import { Button, Card } from '@/components/ui'
import { skillApi, componentApi } from '@/lib/skill'
import { ApiError } from '@/lib/api'
import { CodeMirrorEditor } from '@/components/editor/CodeMirrorEditor'
import { MarkdownPreview } from '@/components/editor/MarkdownPreview'
import { EditorProvider, useEditor } from './EditorContext'
import { MetadataPanel } from './MetadataPanel'
import { ComponentTabs } from './ComponentTabs'

interface SkillEditPageProps {
  params: Promise<{ id: string }>
}

export default function SkillEditPage({ params }: SkillEditPageProps) {
  const { id } = use(params)

  return (
    <EditorProvider>
      <SkillEditor skillId={id} />
    </EditorProvider>
  )
}

/** 편집기 내부 컴포넌트 (EditorProvider 내부에서 useEditor 사용) */
function SkillEditor({ skillId }: { skillId: string }) {
  const router = useRouter()
  const { state, dispatch } = useEditor()
  const [isLoading, setIsLoading] = useState(true)
  const [error, setError] = useState('')
  const [isBottomOpen, setIsBottomOpen] = useState(true)

  // 스킬 데이터 로드
  useEffect(() => {
    async function fetchData() {
      setIsLoading(true)
      setError('')
      try {
        const [skill, components] = await Promise.all([
          skillApi.getForEdit(skillId),
          componentApi.getAll(skillId).catch(() => []),
        ])
        dispatch({ type: 'INIT_SKILL', payload: { skill, components } })
      } catch (err) {
        if (err instanceof ApiError) {
          setError(err.message)
        } else {
          setError('스킬을 불러오는 중 오류가 발생했습니다')
        }
      } finally {
        setIsLoading(false)
      }
    }
    fetchData()
  }, [skillId, dispatch])

  // 저장 함수
  const handleSave = useCallback(async (): Promise<boolean> => {
    if (state.isSaving || !state.skill) return false

    dispatch({ type: 'SAVE_START' })
    try {
      const priceValue = state.metadataForm.price
        ? Number(state.metadataForm.price)
        : undefined

      await skillApi.update(skillId, {
        title: state.metadataForm.title,
        description: state.metadataForm.description,
        categoryId: state.metadataForm.categoryId || undefined,
        tags: state.metadataForm.tags,
        license: state.metadataForm.license,
        price: priceValue,
        previewContent: state.metadataForm.previewContent || undefined,
        thumbnailUrl: state.metadataForm.thumbnailUrl || undefined,
        skillMd: state.skillMd,
      })

      dispatch({ type: 'SAVE_SUCCESS', payload: new Date().toISOString() })
      return true
    } catch (err) {
      dispatch({ type: 'SAVE_ERROR' })
      setError(err instanceof ApiError ? err.message : '저장 중 오류가 발생했습니다')
      return false
    }
  }, [skillId, state.isSaving, state.skill, state.metadataForm, state.skillMd, dispatch])

  // Cmd/Ctrl+S 단축키
  useEffect(() => {
    function handleKeyDown(e: KeyboardEvent) {
      if ((e.metaKey || e.ctrlKey) && e.key === 's') {
        e.preventDefault()
        handleSave()
      }
    }
    window.addEventListener('keydown', handleKeyDown)
    return () => window.removeEventListener('keydown', handleKeyDown)
  }, [handleSave])

  // beforeunload 경고
  useEffect(() => {
    function handleBeforeUnload(e: BeforeUnloadEvent) {
      if (state.isDirty) {
        e.preventDefault()
      }
    }
    window.addEventListener('beforeunload', handleBeforeUnload)
    return () => window.removeEventListener('beforeunload', handleBeforeUnload)
  }, [state.isDirty])

  // SKILL.md 에디터 변경 핸들러
  function handleEditorChange(value: string) {
    dispatch({ type: 'UPDATE_SKILL_MD', payload: value })
  }

  // 게시
  async function handlePublish() {
    if (!state.skill) return
    try {
      // 저장 먼저
      if (state.isDirty) {
        const saved = await handleSave()
        if (!saved) return
      }
      await skillApi.publish(skillId)
      router.push(`/dashboard/skills/${skillId}`)
    } catch (err) {
      setError(err instanceof ApiError ? err.message : '게시 중 오류가 발생했습니다')
    }
  }

  if (isLoading) {
    return (
      <div className="flex items-center justify-center h-64">
        <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
      </div>
    )
  }

  if (error && !state.skill) {
    return (
      <div className="max-w-4xl">
        <div className="rounded-lg bg-error/10 p-4 text-error text-sm">
          {error}
          <button
            onClick={() => router.push('/dashboard/skills')}
            className="ml-3 underline"
          >
            목록으로 돌아가기
          </button>
        </div>
      </div>
    )
  }

  if (!state.skill) return null

  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      {/* 툴바 */}
      <div className="shrink-0 flex items-center justify-between px-4 py-2 border-b border-outline-variant/20 bg-surface-container-low">
        {/* Breadcrumb */}
        <nav className="flex items-center gap-2 text-sm text-on-surface-variant min-w-0">
          <button
            onClick={() => router.push('/dashboard/skills')}
            className="hover:text-on-surface transition-colors shrink-0"
          >
            내 스킬
          </button>
          <span className="shrink-0">/</span>
          <button
            onClick={() => router.push(`/dashboard/skills/${skillId}`)}
            className="hover:text-on-surface transition-colors truncate max-w-48"
          >
            {state.skill.title}
          </button>
          <span className="shrink-0">/</span>
          <span className="text-on-surface shrink-0">편집</span>
        </nav>

        {/* 액션 */}
        <div className="flex items-center gap-2 shrink-0">
          {state.isDirty && (
            <span className="text-xs text-tertiary">저장하지 않은 변경사항</span>
          )}
          {state.lastSavedAt && !state.isDirty && (
            <span className="text-xs text-on-surface-variant">
              {formatTime(state.lastSavedAt)} 저장됨
            </span>
          )}
          <Button
            variant="secondary"
            size="sm"
            onClick={handleSave}
            isLoading={state.isSaving}
          >
            저장 (Ctrl+S)
          </Button>
          <Button
            size="sm"
            onClick={handlePublish}
          >
            게시
          </Button>
        </div>
      </div>

      {/* 인라인 에러 */}
      {error && (
        <div className="shrink-0 mx-4 mt-2 rounded-lg bg-error/10 p-3 text-error text-sm">
          {error}
        </div>
      )}

      {/* 에디터 + 미리보기 (좌우 split) */}
      <div className="flex-1 flex min-h-0">
        {/* 좌: CodeMirror 에디터 */}
        <div className="flex-1 min-w-0 flex flex-col border-r border-outline-variant/20">
          <div className="shrink-0 px-3 py-1.5 text-xs font-medium text-on-surface-variant bg-surface-container border-b border-outline-variant/20">
            SKILL.md
          </div>
          <CodeMirrorEditor
            value={state.skillMd}
            onChange={handleEditorChange}
            className="flex-1 min-h-0"
            placeholder="SKILL.md 내용을 작성하세요..."
          />
        </div>

        {/* 우: Markdown 미리보기 */}
        <div className="flex-1 min-w-0 flex flex-col">
          <div className="shrink-0 px-3 py-1.5 text-xs font-medium text-on-surface-variant bg-surface-container border-b border-outline-variant/20">
            미리보기
          </div>
          <MarkdownPreview
            content={state.skillMd}
            errors={state.parseErrors}
            className="flex-1 min-h-0"
          />
        </div>
      </div>

      {/* 하단: 메타데이터 + 컴포넌트 (접을 수 있음) */}
      <div className="shrink-0 border-t border-outline-variant/20">
        <button
          onClick={() => setIsBottomOpen(!isBottomOpen)}
          className="w-full px-4 py-1.5 text-xs font-medium text-on-surface-variant bg-surface-container-low hover:bg-surface-container transition-colors flex items-center justify-between"
        >
          <span>메타데이터 & 컴포넌트</span>
          <span className={`transition-transform ${isBottomOpen ? 'rotate-180' : ''}`}>
            ▲
          </span>
        </button>

        {isBottomOpen && (
          <div className="flex border-t border-outline-variant/20 max-h-80 overflow-hidden">
            {/* 메타데이터 패널 */}
            <Card variant="outlined" className="flex-1 overflow-y-auto border-0 rounded-none border-r border-outline-variant/20">
              <MetadataPanel />
            </Card>

            {/* 컴포넌트 탭 */}
            <Card variant="outlined" className="flex-1 overflow-y-auto border-0 rounded-none">
              <ComponentTabs />
            </Card>
          </div>
        )}
      </div>
    </div>
  )
}

/** 시간 포맷 (HH:MM) */
function formatTime(isoString: string): string {
  const d = new Date(isoString)
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}
