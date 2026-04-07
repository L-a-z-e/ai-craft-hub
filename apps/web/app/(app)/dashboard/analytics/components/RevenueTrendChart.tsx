'use client'

import { Card } from '@/components/ui/Card'
import type { RevenueTrendPoint } from '@aicrafthub/shared'

export default function RevenueTrendChart({ data }: { data: RevenueTrendPoint[] }) {
  if (data.length === 0) {
    return (
      <Card className="p-6">
        <h3 className="text-lg font-semibold text-on-surface mb-4">수익 추이</h3>
        <p className="text-on-surface-variant text-sm text-center py-8">데이터가 없습니다</p>
      </Card>
    )
  }

  const maxRevenue = Math.max(...data.map((d) => d.revenue), 1)

  return (
    <Card className="p-6">
      <h3 className="text-lg font-semibold text-on-surface mb-4">수익 추이</h3>
      <div className="flex items-end gap-1 h-40">
        {data.map((point) => {
          const height = (point.revenue / maxRevenue) * 100
          return (
            <div key={point.date} className="flex-1 flex flex-col items-center group relative">
              <div
                className="w-full bg-primary/30 hover:bg-primary/50 rounded-t transition-all min-h-[2px]"
                style={{ height: `${Math.max(height, 2)}%` }}
              />
              {/* 툴팁 */}
              <div className="absolute bottom-full mb-2 hidden group-hover:block bg-surface-container-highest text-on-surface text-xs px-2 py-1 rounded shadow-lg whitespace-nowrap z-10">
                {point.date}: ₩{point.revenue.toLocaleString()} ({point.sales}건)
              </div>
            </div>
          )
        })}
      </div>
      <div className="flex justify-between mt-2">
        <span className="text-[10px] text-on-surface-variant">{data[0]?.date}</span>
        <span className="text-[10px] text-on-surface-variant">{data[data.length - 1]?.date}</span>
      </div>
    </Card>
  )
}
