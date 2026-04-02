'use client'

import { Tabs } from '@/components/ui'
import { useEditor } from './EditorContext'
import type { ComponentType } from '@aicrafthub/shared'

const COMPONENT_TABS = [
  { key: 'PROMPT', label: 'Prompt' },
  { key: 'CONTEXT', label: 'Context' },
  { key: 'TOOL', label: 'Tool' },
  { key: 'OUTPUT', label: 'Output' },
]

const COMPONENT_PLACEHOLDERS: Record<string, string> = {
  PROMPT: '사용자에게 전달할 프롬프트를 작성하세요...',
  CONTEXT: '모델에 제공할 컨텍스트 정보를 작성하세요...',
  TOOL: '도구 정의 및 사용 방법을 작성하세요...',
  OUTPUT: '출력 형식과 예시를 작성하세요...',
}

/** 스킬 컴포넌트 편집 탭 */
export function ComponentTabs() {
  const { state, dispatch } = useEditor()
  const { activeComponentTab, parsedComponents } = state

  // 현재 활성 탭의 컴포넌트 content
  const activeComponent = parsedComponents.find((c) => c.type === activeComponentTab)
  const activeContent = activeComponent?.content || ''

  function handleTabChange(key: string) {
    dispatch({ type: 'SET_ACTIVE_TAB', payload: key as ComponentType })
  }

  function handleContentChange(content: string) {
    dispatch({
      type: 'UPDATE_COMPONENT',
      payload: { type: activeComponentTab, content },
    })
  }

  return (
    <div className="flex flex-col">
      <Tabs
        tabs={COMPONENT_TABS}
        activeTab={activeComponentTab}
        onTabChange={handleTabChange}
      />
      <div className="p-3">
        <textarea
          value={activeContent}
          onChange={(e) => handleContentChange(e.target.value)}
          placeholder={COMPONENT_PLACEHOLDERS[activeComponentTab]}
          rows={8}
          className="w-full px-3 py-2.5 bg-surface-container-lowest rounded-lg text-sm text-on-surface placeholder:text-outline border-b-2 border-outline-variant/30 focus:border-primary-container focus:outline-none resize-y font-mono"
        />
      </div>
    </div>
  )
}
