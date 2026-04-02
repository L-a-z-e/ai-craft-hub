'use client'

import { createContext, useContext, useReducer, type ReactNode, type Dispatch } from 'react'
import type { EditorState, EditorAction } from './types'
import { editorReducer, initialEditorState } from './editorReducer'

interface EditorContextValue {
  state: EditorState
  dispatch: Dispatch<EditorAction>
}

const EditorContext = createContext<EditorContextValue | null>(null)

/** 편집기 상태를 제공하는 Provider */
export function EditorProvider({ children }: { children: ReactNode }) {
  const [state, dispatch] = useReducer(editorReducer, initialEditorState)

  return (
    <EditorContext.Provider value={{ state, dispatch }}>
      {children}
    </EditorContext.Provider>
  )
}

/** 편집기 상태와 dispatch를 사용하는 hook */
export function useEditor(): EditorContextValue {
  const context = useContext(EditorContext)
  if (!context) {
    throw new Error('useEditor는 EditorProvider 내부에서 사용해야 합니다')
  }
  return context
}
