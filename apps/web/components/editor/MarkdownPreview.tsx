'use client'

import { useState, useEffect, type ComponentType as ReactComponentType } from 'react'
import type { ParseError } from '@/lib/skill-md-parser'

interface MarkdownPreviewProps {
  content: string
  errors?: ParseError[]
  className?: string
}

/**
 * Markdown 미리보기 컴포넌트
 *
 * react-markdown은 ESM only이므로 dynamic import를 사용한다.
 */
export function MarkdownPreview({ content, errors = [], className = '' }: MarkdownPreviewProps) {
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const [MarkdownComponent, setMarkdownComponent] = useState<ReactComponentType<any> | null>(null)
  // eslint-disable-next-line @typescript-eslint/no-explicit-any
  const [remarkGfmPlugin, setRemarkGfmPlugin] = useState<any>(null)

  useEffect(() => {
    async function loadMarkdown() {
      const [mdModule, gfmModule] = await Promise.all([
        import('react-markdown'),
        import('remark-gfm'),
      ])
      setMarkdownComponent(() => mdModule.default)
      setRemarkGfmPlugin(() => gfmModule.default)
    }
    loadMarkdown()
  }, [])

  const errorCount = errors.filter((e) => e.type === 'error').length
  const warningCount = errors.filter((e) => e.type === 'warning').length

  return (
    <div className={`flex flex-col h-full ${className}`}>
      {/* 검증 결과 */}
      {errors.length > 0 && (
        <div className="shrink-0 border-b border-outline-variant/20 p-3 space-y-1.5">
          {errorCount > 0 && (
            <p className="text-xs font-medium text-error">
              {errorCount}개 오류
            </p>
          )}
          {warningCount > 0 && (
            <p className="text-xs font-medium text-tertiary">
              {warningCount}개 경고
            </p>
          )}
          <ul className="space-y-1">
            {errors.map((error, idx) => (
              <li
                key={idx}
                className={`text-xs flex items-start gap-1.5 ${
                  error.type === 'error' ? 'text-error' : 'text-tertiary'
                }`}
              >
                <span className="shrink-0 mt-0.5">
                  {error.type === 'error' ? '●' : '▲'}
                </span>
                <span>
                  <span className="font-mono">{error.field}</span>: {error.message}
                </span>
              </li>
            ))}
          </ul>
        </div>
      )}

      {/* 미리보기 본문 */}
      <div className="flex-1 overflow-auto p-4">
        {MarkdownComponent ? (
          <div className="prose-craft-hub">
            <MarkdownComponent
              remarkPlugins={remarkGfmPlugin ? [remarkGfmPlugin] : []}
              disallowedElements={['script', 'iframe', 'object', 'embed', 'form', 'input']}
              unwrapDisallowed={true}
            >
              {content}
            </MarkdownComponent>
          </div>
        ) : (
          <div className="flex items-center justify-center h-32">
            <div className="animate-spin h-5 w-5 border-2 border-primary border-t-transparent rounded-full" />
          </div>
        )}
      </div>
    </div>
  )
}
