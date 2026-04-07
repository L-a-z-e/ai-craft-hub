'use client'

import { useState, useEffect, useCallback } from 'react'
import { discussionApi } from '@/lib/community'
import type { DiscussionSummary, DiscussionDetail } from '@aicrafthub/shared'

interface DiscussionSectionProps {
  skillId: string
  currentUserId: string | null
  skillAuthorId: string
}

export function DiscussionSection({ skillId, currentUserId, skillAuthorId }: DiscussionSectionProps) {
  const [questions, setQuestions] = useState<DiscussionSummary[]>([])
  const [totalPages, setTotalPages] = useState(0)
  const [page, setPage] = useState(0)
  const [loading, setLoading] = useState(true)
  const [showForm, setShowForm] = useState(false)
  const [expandedId, setExpandedId] = useState<string | null>(null)

  const fetchQuestions = useCallback(async () => {
    setLoading(true)
    try {
      const result = await discussionApi.list(skillId, page)
      setQuestions(result.items)
      setTotalPages(result.totalPages)
    } catch {
      setQuestions([])
    } finally {
      setLoading(false)
    }
  }, [skillId, page])

  useEffect(() => { fetchQuestions() }, [fetchQuestions])

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <h3 className="text-lg font-semibold text-on-surface">토론</h3>
        {currentUserId && (
          <button
            onClick={() => setShowForm(!showForm)}
            className="text-sm text-primary hover:text-primary/80 font-medium"
          >
            {showForm ? '취소' : '질문하기'}
          </button>
        )}
      </div>

      {showForm && currentUserId && (
        <QuestionForm
          skillId={skillId}
          onCreated={() => {
            setShowForm(false)
            setPage(0)
            fetchQuestions()
          }}
        />
      )}

      {loading ? (
        <div className="flex justify-center py-8">
          <div className="animate-spin h-6 w-6 border-2 border-primary border-t-transparent rounded-full" />
        </div>
      ) : questions.length === 0 ? (
        <p className="text-sm text-on-surface-variant text-center py-8">아직 질문이 없습니다.</p>
      ) : (
        <div className="space-y-3">
          {questions.map((q) => (
            <QuestionItem
              key={q.id}
              question={q}
              skillId={skillId}
              currentUserId={currentUserId}
              skillAuthorId={skillAuthorId}
              isExpanded={expandedId === q.id}
              onToggle={() => setExpandedId(expandedId === q.id ? null : q.id)}
            />
          ))}
        </div>
      )}

      {totalPages > 1 && (
        <div className="flex justify-center gap-2 pt-2">
          <button
            onClick={() => setPage((p) => Math.max(0, p - 1))}
            disabled={page === 0}
            className="px-3 py-1 text-sm rounded-lg bg-surface-container-high disabled:opacity-30"
          >
            이전
          </button>
          <span className="px-3 py-1 text-sm text-on-surface-variant">
            {page + 1} / {totalPages}
          </span>
          <button
            onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
            disabled={page >= totalPages - 1}
            className="px-3 py-1 text-sm rounded-lg bg-surface-container-high disabled:opacity-30"
          >
            다음
          </button>
        </div>
      )}
    </div>
  )
}

function QuestionForm({ skillId, onCreated }: { skillId: string; onCreated: () => void }) {
  const [title, setTitle] = useState('')
  const [content, setContent] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault()
    if (!title.trim() || !content.trim()) return
    setSubmitting(true)
    try {
      await discussionApi.create(skillId, { title: title.trim(), content: content.trim() })
      onCreated()
    } catch {
      // 에러 처리 생략
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <form onSubmit={handleSubmit} className="rounded-xl border border-outline-variant/20 p-4 space-y-3">
      <input
        type="text"
        value={title}
        onChange={(e) => setTitle(e.target.value)}
        placeholder="질문 제목"
        className="w-full px-3 py-2 bg-surface-container-lowest rounded-lg text-sm text-on-surface border border-outline-variant/20 outline-none focus:border-primary"
      />
      <textarea
        value={content}
        onChange={(e) => setContent(e.target.value)}
        placeholder="질문 내용을 작성하세요..."
        rows={3}
        className="w-full px-3 py-2 bg-surface-container-lowest rounded-lg text-sm text-on-surface border border-outline-variant/20 outline-none focus:border-primary resize-none"
      />
      <div className="flex justify-end">
        <button
          type="submit"
          disabled={submitting || !title.trim() || !content.trim()}
          className="px-4 py-2 bg-primary text-on-primary text-sm font-medium rounded-lg hover:brightness-110 disabled:opacity-50"
        >
          {submitting ? '작성 중...' : '질문 등록'}
        </button>
      </div>
    </form>
  )
}

function QuestionItem({
  question,
  skillId,
  currentUserId,
  skillAuthorId,
  isExpanded,
  onToggle,
}: {
  question: DiscussionSummary
  skillId: string
  currentUserId: string | null
  skillAuthorId: string
  isExpanded: boolean
  onToggle: () => void
}) {
  const [detail, setDetail] = useState<DiscussionDetail | null>(null)
  const [replyContent, setReplyContent] = useState('')
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    if (isExpanded && !detail) {
      discussionApi.getById(skillId, question.id).then(setDetail).catch(() => {})
    }
  }, [isExpanded, detail, skillId, question.id])

  async function handleReply(e: React.FormEvent) {
    e.preventDefault()
    if (!replyContent.trim()) return
    setSubmitting(true)
    try {
      await discussionApi.createReply(skillId, question.id, { content: replyContent.trim() })
      setReplyContent('')
      const updated = await discussionApi.getById(skillId, question.id)
      setDetail(updated)
    } catch {
      // 에러 처리 생략
    } finally {
      setSubmitting(false)
    }
  }

  async function handleAccept(replyId: string) {
    try {
      await discussionApi.accept(skillId, replyId)
      const updated = await discussionApi.getById(skillId, question.id)
      setDetail(updated)
    } catch {
      // 에러 처리 생략
    }
  }

  const timeAgo = formatTimeAgo(question.createdAt)

  return (
    <div className="rounded-xl border border-outline-variant/20 overflow-hidden">
      <button
        onClick={onToggle}
        className="w-full text-left p-4 hover:bg-surface-container-high/50 transition-colors"
      >
        <div className="flex items-start justify-between gap-2">
          <div className="min-w-0">
            <h4 className="text-sm font-medium text-on-surface truncate">{question.title}</h4>
            <div className="flex items-center gap-2 mt-1 text-xs text-on-surface-variant">
              <span>{question.authorNickname || '익명'}</span>
              <span>&middot;</span>
              <span>{timeAgo}</span>
              <span>&middot;</span>
              <span>답변 {question.replyCount}</span>
            </div>
          </div>
          <svg
            className={`w-4 h-4 shrink-0 text-on-surface-variant transition-transform ${isExpanded ? 'rotate-180' : ''}`}
            fill="none" stroke="currentColor" viewBox="0 0 24 24"
          >
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
          </svg>
        </div>
      </button>

      {isExpanded && (
        <div className="border-t border-outline-variant/20 p-4 space-y-3">
          <p className="text-sm text-on-surface whitespace-pre-wrap">{question.content}</p>

          {detail?.replies && detail.replies.length > 0 && (
            <div className="space-y-2 pl-4 border-l-2 border-outline-variant/20">
              {detail.replies.map((reply) => (
                <div key={reply.id} className="rounded-lg bg-surface-container-low p-3">
                  <div className="flex items-center justify-between gap-2">
                    <div className="flex items-center gap-2 text-xs text-on-surface-variant">
                      <span className="font-medium">{reply.authorNickname || '익명'}</span>
                      <span>&middot;</span>
                      <span>{formatTimeAgo(reply.createdAt)}</span>
                      {reply.isAccepted && (
                        <span className="px-1.5 py-0.5 bg-secondary-container text-on-secondary-container rounded text-[10px] font-medium">
                          채택됨
                        </span>
                      )}
                    </div>
                    {currentUserId === skillAuthorId && !reply.isAccepted && (
                      <button
                        onClick={() => handleAccept(reply.id)}
                        className="text-[10px] text-primary hover:text-primary/80 font-medium"
                      >
                        채택
                      </button>
                    )}
                  </div>
                  <p className="text-sm text-on-surface mt-1 whitespace-pre-wrap">{reply.content}</p>
                </div>
              ))}
            </div>
          )}

          {currentUserId && (
            <form onSubmit={handleReply} className="flex gap-2 pt-2">
              <input
                type="text"
                value={replyContent}
                onChange={(e) => setReplyContent(e.target.value)}
                placeholder="답변 작성..."
                className="flex-1 px-3 py-2 bg-surface-container-lowest rounded-lg text-sm border border-outline-variant/20 outline-none focus:border-primary"
              />
              <button
                type="submit"
                disabled={submitting || !replyContent.trim()}
                className="px-3 py-2 bg-primary text-on-primary text-sm rounded-lg hover:brightness-110 disabled:opacity-50 shrink-0"
              >
                답변
              </button>
            </form>
          )}
        </div>
      )}
    </div>
  )
}

function formatTimeAgo(dateStr: string): string {
  const diff = Date.now() - new Date(dateStr).getTime()
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return '방금 전'
  if (minutes < 60) return `${minutes}분 전`
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return `${hours}시간 전`
  const days = Math.floor(hours / 24)
  if (days < 30) return `${days}일 전`
  return new Date(dateStr).toLocaleDateString('ko-KR')
}
