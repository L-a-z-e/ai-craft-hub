'use client'

interface MarketSearchBarProps {
  value: string
  onChange: (value: string) => void
  onSearch: () => void
}

export function MarketSearchBar({ value, onChange, onSearch }: MarketSearchBarProps) {
  return (
    <div className="relative">
      <input
        type="text"
        value={value}
        onChange={(e) => onChange(e.target.value)}
        onKeyDown={(e) => e.key === 'Enter' && onSearch()}
        placeholder="스킬 검색..."
        className="w-full px-4 py-3 pl-11 bg-surface-container-lowest rounded-xl text-on-surface border-b-2 border-outline-variant/20 focus:border-primary-container transition-colors outline-none"
      />
      <svg className="absolute left-3.5 top-1/2 -translate-y-1/2 w-5 h-5 text-on-surface-variant" fill="none" stroke="currentColor" viewBox="0 0 24 24">
        <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
      </svg>
    </div>
  )
}
