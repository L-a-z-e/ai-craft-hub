'use client'

import { useRef, useEffect } from 'react'
import type { EditorView as EditorViewType } from '@codemirror/view'

interface CodeMirrorEditorProps {
  value: string
  onChange: (value: string) => void
  className?: string
  readOnly?: boolean
  placeholder?: string
}

/**
 * CodeMirror 래퍼 컴포넌트
 *
 * SSR 방지를 위해 useEffect 내에서만 EditorView를 생성한다.
 * 외부 value 변경 시 cursor 위치를 보존한다.
 */
export function CodeMirrorEditor({
  value,
  onChange,
  className = '',
  readOnly = false,
  placeholder: placeholderText,
}: CodeMirrorEditorProps) {
  const containerRef = useRef<HTMLDivElement>(null)
  const viewRef = useRef<EditorViewType | null>(null)
  const onChangeRef = useRef(onChange)
  const isExternalUpdate = useRef(false)

  // onChange ref를 최신 상태로 유지
  useEffect(() => {
    onChangeRef.current = onChange
  }, [onChange])

  // EditorView 초기화 (SSR 방지)
  useEffect(() => {
    if (!containerRef.current) return

    let view: EditorViewType | null = null

    async function initEditor() {
      // dynamic import로 SSR 방지
      const [
        { EditorView, lineNumbers, highlightActiveLine, keymap, placeholder },
        { EditorState },
        { markdown },
        { defaultKeymap, history, historyKeymap },
        { bracketMatching },
        { craftHubTheme, craftHubHighlightStyle },
      ] = await Promise.all([
        import('@codemirror/view'),
        import('@codemirror/state'),
        import('@codemirror/lang-markdown'),
        import('@codemirror/commands'),
        import('@codemirror/language'),
        import('@/lib/codemirror-theme'),
      ])

      if (!containerRef.current) return

      const updateListener = EditorView.updateListener.of((update) => {
        if (update.docChanged && !isExternalUpdate.current) {
          onChangeRef.current(update.state.doc.toString())
        }
      })

      const extensions = [
        lineNumbers(),
        highlightActiveLine(),
        bracketMatching(),
        history(),
        markdown(),
        craftHubTheme,
        craftHubHighlightStyle,
        EditorView.lineWrapping,
        keymap.of([...defaultKeymap, ...historyKeymap]),
        updateListener,
      ]

      if (placeholderText) {
        extensions.push(placeholder(placeholderText))
      }

      if (readOnly) {
        extensions.push(EditorState.readOnly.of(true))
      }

      const state = EditorState.create({
        doc: value,
        extensions,
      })

      view = new EditorView({
        state,
        parent: containerRef.current,
      })

      viewRef.current = view
    }

    initEditor()

    return () => {
      if (viewRef.current) {
        viewRef.current.destroy()
        viewRef.current = null
      }
    }
    // 초기화는 마운트 시 한 번만
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  // 외부 value 변경 시 에디터 업데이트 (cursor 보존)
  useEffect(() => {
    const view = viewRef.current
    if (!view) return

    const currentValue = view.state.doc.toString()
    if (currentValue === value) return

    isExternalUpdate.current = true
    try {
      const cursorPos = Math.min(view.state.selection.main.head, value.length)

      view.dispatch({
        changes: {
          from: 0,
          to: currentValue.length,
          insert: value,
        },
        selection: { anchor: cursorPos },
      })
    } finally {
      isExternalUpdate.current = false
    }
  }, [value])

  return (
    <div
      ref={containerRef}
      className={`overflow-auto rounded-lg border border-outline-variant/20 ${className}`}
    />
  )
}
