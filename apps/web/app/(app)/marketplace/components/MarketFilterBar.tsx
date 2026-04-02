'use client'

import type { Category, MarketSortOption } from '@aicrafthub/shared'

const SORT_OPTIONS: { value: MarketSortOption; label: string }[] = [
  { value: 'newest', label: '최신순' },
  { value: 'popular', label: '인기순' },
  { value: 'top_rated', label: '평점순' },
]

interface MarketFilterBarProps {
  sort: MarketSortOption
  onSortChange: (sort: MarketSortOption) => void
  categories: Category[]
  selectedCategory: string
  onCategoryChange: (categoryId: string) => void
}

export function MarketFilterBar({
  sort,
  onSortChange,
  categories,
  selectedCategory,
  onCategoryChange,
}: MarketFilterBarProps) {
  return (
    <div className="flex flex-wrap items-center gap-3">
      {/* 카테고리 칩 */}
      <div className="flex items-center gap-2 overflow-x-auto pb-1">
        <button
          onClick={() => onCategoryChange('')}
          className={`px-3 py-1.5 rounded-lg text-sm whitespace-nowrap transition-colors ${
            !selectedCategory
              ? 'bg-primary-container/20 text-primary font-medium'
              : 'bg-surface-container-high text-on-surface-variant hover:bg-surface-container-highest'
          }`}
        >
          전체
        </button>
        {categories.map((cat) => (
          <button
            key={cat.id}
            onClick={() => onCategoryChange(cat.id)}
            className={`px-3 py-1.5 rounded-lg text-sm whitespace-nowrap transition-colors ${
              selectedCategory === cat.id
                ? 'bg-primary-container/20 text-primary font-medium'
                : 'bg-surface-container-high text-on-surface-variant hover:bg-surface-container-highest'
            }`}
          >
            {cat.name}
          </button>
        ))}
      </div>

      {/* 정렬 */}
      <div className="ml-auto flex items-center gap-2">
        {SORT_OPTIONS.map((opt) => (
          <button
            key={opt.value}
            onClick={() => onSortChange(opt.value)}
            className={`px-3 py-1.5 rounded-lg text-sm transition-colors ${
              sort === opt.value
                ? 'bg-secondary-container/20 text-secondary font-medium'
                : 'text-on-surface-variant hover:bg-surface-container-high'
            }`}
          >
            {opt.label}
          </button>
        ))}
      </div>
    </div>
  )
}
