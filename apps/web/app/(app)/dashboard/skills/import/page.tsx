'use client'

import { useState, useRef, type DragEvent, type ChangeEvent } from 'react'
import { useRouter } from 'next/navigation'
import { Button, Card, Tabs, Textarea } from '@/components/ui'
import { skillApi } from '@/lib/skill'
import { ApiError } from '@/lib/api'

export default function ImportSkillPage() {
  const router = useRouter()

  const [activeTab, setActiveTab] = useState('paste')
  const [content, setContent] = useState('')
  const [fileName, setFileName] = useState('')
  const [error, setError] = useState('')
  const [isImporting, setIsImporting] = useState(false)
  const [isDragging, setIsDragging] = useState(false)

  const fileInputRef = useRef<HTMLInputElement>(null)

  const MAX_FILE_SIZE = 1 * 1024 * 1024 // 1MB

  function handleFileRead(file: File) {
    if (!file.name.endsWith('.md')) {
      setError('.md 파일만 지원합니다')
      return
    }

    if (file.size > MAX_FILE_SIZE) {
      setError('파일 크기는 1MB 이하여야 합니다')
      return
    }

    const reader = new FileReader()
    reader.onload = (e) => {
      const text = e.target?.result
      if (typeof text === 'string') {
        setContent(text)
        setFileName(file.name)
        setError('')
      }
    }
    reader.onerror = () => {
      setError('파일을 읽는 중 오류가 발생했습니다')
    }
    reader.readAsText(file)
  }

  function handleDragOver(e: DragEvent) {
    e.preventDefault()
    setIsDragging(true)
  }

  function handleDragLeave(e: DragEvent) {
    e.preventDefault()
    setIsDragging(false)
  }

  function handleDrop(e: DragEvent) {
    e.preventDefault()
    setIsDragging(false)

    const file = e.dataTransfer.files[0]
    if (file) {
      handleFileRead(file)
    }
  }

  function handleFileChange(e: ChangeEvent<HTMLInputElement>) {
    const file = e.target.files?.[0]
    if (file) {
      handleFileRead(file)
    }
  }

  async function handleImport() {
    if (!content.trim()) return

    setError('')
    setIsImporting(true)

    try {
      const newSkill = await skillApi.importSkillMd({ content })
      router.push(`/dashboard/skills/${newSkill.id}/edit`)
    } catch (err) {
      if (err instanceof ApiError) {
        setError(err.message)
      } else {
        setError('스킬 가져오기 중 오류가 발생했습니다')
      }
    } finally {
      setIsImporting(false)
    }
  }

  const tabs = [
    { key: 'paste', label: '텍스트 붙여넣기' },
    { key: 'upload', label: '파일 업로드' },
  ]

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
        <span className="text-on-surface font-medium">SKILL.md 가져오기</span>
      </nav>

      <h1 className="text-2xl font-bold text-on-surface">SKILL.md 가져오기</h1>

      <p className="text-sm text-on-surface-variant">
        기존 SKILL.md 파일의 내용을 붙여넣거나 파일을 업로드하여 새 스킬을 생성합니다.
      </p>

      {/* 탭 */}
      <Tabs tabs={tabs} activeTab={activeTab} onTabChange={setActiveTab} />

      {/* 텍스트 붙여넣기 탭 */}
      {activeTab === 'paste' && (
        <Textarea
          label="SKILL.md 내용"
          rows={20}
          value={content}
          onChange={(e) => setContent(e.target.value)}
          placeholder="SKILL.md 내용을 붙여넣으세요..."
        />
      )}

      {/* 파일 업로드 탭 */}
      {activeTab === 'upload' && (
        <div className="space-y-3">
          <label className="block text-sm font-medium text-on-surface-variant">
            파일 선택
          </label>
          <div
            onDragOver={handleDragOver}
            onDragLeave={handleDragLeave}
            onDrop={handleDrop}
            onClick={() => fileInputRef.current?.click()}
            className={`flex flex-col items-center justify-center gap-3 py-16 px-4 rounded-xl border-2 border-dashed cursor-pointer transition-colors ${
              isDragging
                ? 'border-primary bg-primary/5'
                : 'border-outline-variant/30 hover:border-outline-variant/60'
            }`}
            role="button"
            tabIndex={0}
            aria-label="파일 업로드 영역"
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault()
                fileInputRef.current?.click()
              }
            }}
          >
            {/* 파일 아이콘 */}
            <svg
              width="48"
              height="48"
              viewBox="0 0 48 48"
              fill="none"
              className="text-on-surface-variant/40"
            >
              <path
                d="M14 6h14l10 10v26a2 2 0 01-2 2H14a2 2 0 01-2-2V8a2 2 0 012-2z"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
              />
              <path
                d="M28 6v10h10M20 28l4-4 4 4M24 24v10"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
              />
            </svg>

            {fileName ? (
              <div className="text-center">
                <p className="text-sm font-medium text-on-surface">{fileName}</p>
                <p className="text-xs text-on-surface-variant mt-1">
                  파일이 로드되었습니다. 다른 파일을 선택하려면 클릭하세요.
                </p>
              </div>
            ) : (
              <div className="text-center">
                <p className="text-sm text-on-surface-variant">
                  .md 파일을 여기에 드래그하거나 클릭하여 선택하세요
                </p>
              </div>
            )}

            <input
              ref={fileInputRef}
              type="file"
              accept=".md"
              onChange={handleFileChange}
              className="hidden"
              aria-hidden="true"
            />
          </div>

          {/* 파일 내용 미리보기 */}
          {content && activeTab === 'upload' && (
            <Card variant="outlined">
              <p className="text-sm font-medium text-on-surface-variant mb-2">미리보기</p>
              <pre className="text-sm text-on-surface whitespace-pre-wrap max-h-64 overflow-y-auto font-mono bg-surface-container-lowest rounded-lg p-3">
                {content}
              </pre>
            </Card>
          )}
        </div>
      )}

      {/* 에러 */}
      {error && (
        <p className="text-sm text-error">{error}</p>
      )}

      {/* 하단 액션 */}
      <div className="flex gap-3 justify-end pt-2">
        <Button variant="ghost" onClick={() => router.push('/dashboard/skills')}>
          취소
        </Button>
        <Button
          onClick={handleImport}
          isLoading={isImporting}
          disabled={!content.trim()}
        >
          스킬 만들기
        </Button>
      </div>
    </div>
  )
}
