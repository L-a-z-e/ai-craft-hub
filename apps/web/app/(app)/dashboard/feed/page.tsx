'use client'

import { useState, useEffect, useCallback } from 'react'
import { useRouter } from 'next/navigation'
import { feedApi } from '@/lib/community'
import { ApiError } from '@/lib/api'
import type { FeedSkill } from '@aicrafthub/shared'

export default function FeedPage() {
  const router = useRouter()
  const [skills, setSkills] = useState<FeedSkill[]>([])
  const [page, setPage] = useState(0)
  const [totalPages, setTotalPages] = useState(0)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const fetchFeed = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      const result = await feedApi.getFeed(page)
      setSkills(result.items)
      setTotalPages(result.totalPages)
    } catch (err) {
      if (err instanceof ApiError && err.status === 401) {
        setError('로그인이 필요합니다.')
      } else {
        setError('피드를 불러올 수 없습니다.')
      }
    } finally {
      setLoading(false)
    }
  }, [page])

  useEffect(() => { fetchFeed() }, [fetchFeed])

  return (
    <div className="max-w-5xl mx-auto">
      <h1 className="text-2xl font-bold text-on-surface mb-6">팔로우 피드</h1>

      {loading ? (
        <div className="flex justify-center py-16">
          <div className="animate-spin h-8 w-8 border-2 border-primary border-t-transparent rounded-full" />
        </div>
      ) : error ? (
        <div className="text-center py-16">
          <p className="text-on-surface-variant">{error}</p>
          <button
            onClick={fetchFeed}
            className="mt-4 px-4 py-2 bg-primary text-on-primary rounded-lg text-sm"
          >
            다시 시도
          </button>
        </div>
      ) : skills.length === 0 ? (
        <div className="text-center py-16">
          <p className="text-on-surface-variant mb-2">팔로우한 창작자가 없거나 아직 게시된 스킬이 없습니다.</p>
          <button
            onClick={() => router.push('/marketplace')}
            className="px-4 py-2 bg-primary text-on-primary rounded-lg text-sm"
          >
            마켓플레이스 둘러보기
          </button>
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {skills.map((skill) => (
              <div
                key={skill.id}
                onClick={() => router.push(`/marketplace/${skill.id}`)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault()
                    router.push(`/marketplace/${skill.id}`)
                  }
                }}
                role="button"
                tabIndex={0}
                className="rounded-xl border border-outline-variant/20 bg-surface-container-low p-4 hover:border-primary/30 hover:shadow-sm transition-all cursor-pointer"
              >
                <h3 className="font-semibold text-on-surface text-sm truncate">{skill.title}</h3>
                <p className="text-xs text-on-surface-variant mt-1 line-clamp-2">{skill.description}</p>
                <div className="flex items-center gap-2 mt-3 text-xs text-on-surface-variant">
                  <span>{skill.authorNickname || '익명'}</span>
                  {skill.categoryName && (
                    <>
                      <span>&middot;</span>
                      <span>{skill.categoryName}</span>
                    </>
                  )}
                </div>
                <div className="flex items-center gap-3 mt-2 text-xs text-on-surface-variant">
                  {skill.avgRating > 0 && <span>★ {skill.avgRating.toFixed(1)}</span>}
                  <span>↓ {skill.downloadCount}</span>
                </div>
                {skill.tags.length > 0 && (
                  <div className="flex flex-wrap gap-1 mt-2">
                    {skill.tags.slice(0, 3).map((tag) => (
                      <span key={tag} className="px-1.5 py-0.5 bg-surface-container-high rounded text-[10px] text-on-surface-variant">
                        {tag}
                      </span>
                    ))}
                  </div>
                )}
              </div>
            ))}
          </div>

          {totalPages > 1 && (
            <div className="flex justify-center gap-2 mt-6">
              <button
                onClick={() => setPage((p) => Math.max(0, p - 1))}
                disabled={page === 0}
                className="px-4 py-2 text-sm rounded-lg bg-surface-container-high text-on-surface disabled:opacity-30"
              >
                이전
              </button>
              <span className="px-4 py-2 text-sm text-on-surface-variant">
                {page + 1} / {totalPages}
              </span>
              <button
                onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
                disabled={page >= totalPages - 1}
                className="px-4 py-2 text-sm rounded-lg bg-surface-container-high text-on-surface disabled:opacity-30"
              >
                다음
              </button>
            </div>
          )}
        </>
      )}
    </div>
  )
}
