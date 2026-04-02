'use client'

import { Suspense, useState, useEffect, useCallback } from 'react'
import { useSearchParams, useRouter } from 'next/navigation'
import { MarketSearchBar } from './components/MarketSearchBar'
import { MarketFilterBar } from './components/MarketFilterBar'
import { MarketSkillCard } from './components/MarketSkillCard'
import { EmptyState } from '@/components/ui/EmptyState'
import { Button } from '@/components/ui/Button'
import { marketApi } from '@/lib/market'
import { api } from '@/lib/api'
import type { MarketSkill, MarketSortOption, Category, PageResponse } from '@aicrafthub/shared'

const VALID_SORTS: MarketSortOption[] = ['newest', 'popular', 'top_rated']

function parseSort(value: string | null): MarketSortOption {
  if (value && VALID_SORTS.includes(value as MarketSortOption)) {
    return value as MarketSortOption
  }
  return 'newest'
}

export default function MarketplacePage() {
  return (
    <Suspense fallback={<LoadingSpinner />}>
      <MarketplaceContent />
    </Suspense>
  )
}

function LoadingSpinner() {
  return (
    <div className="flex items-center justify-center py-20">
      <div className="w-8 h-8 border-2 border-primary-container border-t-transparent rounded-full animate-spin" />
    </div>
  )
}

function MarketplaceContent() {
  const searchParams = useSearchParams()
  const router = useRouter()

  const [skills, setSkills] = useState<MarketSkill[]>([])
  const [categories, setCategories] = useState<Category[]>([])
  const [isLoading, setIsLoading] = useState(true)
  const [fetchError, setFetchError] = useState<string | null>(null)
  const [totalPages, setTotalPages] = useState(0)
  const [totalElements, setTotalElements] = useState(0)

  const [query, setQuery] = useState(searchParams.get('q') ?? '')
  const [sort, setSort] = useState<MarketSortOption>(parseSort(searchParams.get('sort')))
  const [selectedCategory, setSelectedCategory] = useState(searchParams.get('categoryId') ?? '')
  const [page, setPage] = useState(Number(searchParams.get('page') ?? '0'))

  const fetchSkills = useCallback(async () => {
    setIsLoading(true)
    setFetchError(null)
    try {
      const result = await marketApi.search({
        q: query || undefined,
        categoryId: selectedCategory || undefined,
        sort,
        page,
        size: 12,
      })
      setSkills(result.items)
      setTotalPages(result.totalPages)
      setTotalElements(result.totalElements)
    } catch (err: unknown) {
      setSkills([])
      setFetchError(err instanceof Error ? err.message : '스킬을 불러올 수 없습니다')
    } finally {
      setIsLoading(false)
    }
  }, [query, sort, selectedCategory, page])

  const fetchCategories = useCallback(async () => {
    try {
      const cats = await api.get<Category[]>('/api/v1/categories')
      setCategories(cats)
    } catch {
      /* 카테고리 로딩 실패 무시 */
    }
  }, [])

  useEffect(() => {
    fetchCategories()
  }, [fetchCategories])

  useEffect(() => {
    fetchSkills()
  }, [fetchSkills])

  const handleSearch = () => {
    setPage(0)
    const params = new URLSearchParams()
    if (query) params.set('q', query)
    if (sort !== 'newest') params.set('sort', sort)
    if (selectedCategory) params.set('categoryId', selectedCategory)
    const qs = params.toString()
    router.replace(`/marketplace${qs ? `?${qs}` : ''}`)
  }

  return (
    <div className="max-w-6xl mx-auto space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-on-surface">마켓플레이스</h1>
        <p className="mt-1 text-sm text-on-surface-variant">
          검증된 AI 스킬을 검색하고 활용하세요
        </p>
      </div>

      <MarketSearchBar value={query} onChange={setQuery} onSearch={handleSearch} />

      <MarketFilterBar
        sort={sort}
        onSortChange={(s) => { setSort(s); setPage(0) }}
        categories={categories}
        selectedCategory={selectedCategory}
        onCategoryChange={(id) => { setSelectedCategory(id); setPage(0) }}
      />

      {isLoading ? (
        <LoadingSpinner />
      ) : fetchError ? (
        <div className="rounded-lg bg-error/10 p-4 text-error text-sm">
          {fetchError}
          <button onClick={fetchSkills} className="ml-3 underline">다시 시도</button>
        </div>
      ) : skills.length === 0 ? (
        <EmptyState
          icon={
            <svg className="w-12 h-12" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
            </svg>
          }
          title="검색 결과가 없습니다"
          description="다른 검색어나 필터로 시도해보세요"
        />
      ) : (
        <>
          <p className="text-sm text-on-surface-variant">
            {totalElements.toLocaleString()}개의 스킬
          </p>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            {skills.map((skill) => (
              <MarketSkillCard key={skill.id} skill={skill} />
            ))}
          </div>

          {/* 페이지네이션 */}
          {totalPages > 1 && (
            <div className="flex items-center justify-center gap-2 pt-4">
              <Button
                variant="ghost"
                size="sm"
                disabled={page === 0}
                onClick={() => setPage(page - 1)}
              >
                이전
              </Button>
              <span className="text-sm text-on-surface-variant font-mono">
                {page + 1} / {totalPages}
              </span>
              <Button
                variant="ghost"
                size="sm"
                disabled={page >= totalPages - 1}
                onClick={() => setPage(page + 1)}
              >
                다음
              </Button>
            </div>
          )}
        </>
      )}
    </div>
  )
}
