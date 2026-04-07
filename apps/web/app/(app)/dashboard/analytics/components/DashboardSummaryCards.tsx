'use client'

import { Card } from '@/components/ui/Card'
import type { DashboardSummary } from '@aicrafthub/shared'

function formatNumber(num: number): string {
  if (num >= 1000000) return `${(num / 1000000).toFixed(1)}M`
  if (num >= 1000) return `${(num / 1000).toFixed(1)}K`
  return num.toLocaleString()
}

function ChangeIndicator({ value }: { value: number }) {
  if (value === 0) return <span className="text-on-surface-variant text-xs">-</span>
  const isPositive = value > 0
  return (
    <span className={`text-xs font-medium ${isPositive ? 'text-secondary' : 'text-error'}`}>
      {isPositive ? '+' : ''}{value.toFixed(1)}%
    </span>
  )
}

export default function DashboardSummaryCards({ summary }: { summary: DashboardSummary }) {
  const cards = [
    { label: '총 수익', value: `₩${formatNumber(summary.totalRevenue)}`, change: summary.revenueChangePercent },
    { label: '판매 건수', value: formatNumber(summary.totalSales), change: summary.salesChangePercent },
    { label: '다운로드', value: formatNumber(summary.totalDownloads), change: null },
  ]

  return (
    <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
      {cards.map((card) => (
        <Card key={card.label} className="p-5">
          <p className="text-on-surface-variant text-sm mb-1">{card.label}</p>
          <div className="flex items-baseline gap-2">
            <span className="text-2xl font-bold text-on-surface">{card.value}</span>
            {card.change !== null && <ChangeIndicator value={card.change} />}
          </div>
        </Card>
      ))}
    </div>
  )
}
