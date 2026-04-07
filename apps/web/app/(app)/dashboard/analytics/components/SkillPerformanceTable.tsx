'use client'

import { Card } from '@/components/ui/Card'
import type { SkillPerformance } from '@aicrafthub/shared'

export default function SkillPerformanceTable({
  skills,
}: {
  skills: SkillPerformance[]
}) {
  if (skills.length === 0) {
    return (
      <Card className="p-6">
        <h3 className="text-lg font-semibold text-on-surface mb-4">스킬 성과</h3>
        <p className="text-on-surface-variant text-sm text-center py-8">
          게시된 스킬이 없습니다
        </p>
      </Card>
    )
  }

  return (
    <Card className="p-6">
      <h3 className="text-lg font-semibold text-on-surface mb-4">스킬 성과</h3>
      <div className="overflow-x-auto">
        <table className="w-full text-sm">
          <thead>
            <tr className="border-b border-surface-container-high">
              <th className="text-left py-2 text-on-surface-variant font-medium">스킬</th>
              <th className="text-right py-2 text-on-surface-variant font-medium">조회</th>
              <th className="text-right py-2 text-on-surface-variant font-medium">구매</th>
              <th className="text-right py-2 text-on-surface-variant font-medium">전환율</th>
              <th className="text-right py-2 text-on-surface-variant font-medium">평점</th>
              <th className="text-right py-2 text-on-surface-variant font-medium">다운로드</th>
            </tr>
          </thead>
          <tbody>
            {skills.map((skill) => (
              <tr
                key={skill.skillId}
                className="border-b border-surface-container last:border-0 hover:bg-surface-container/50 transition"
              >
                <td className="py-3 text-on-surface font-medium max-w-[200px] truncate">
                  {skill.title}
                </td>
                <td className="py-3 text-right text-on-surface-variant">
                  {skill.views.toLocaleString()}
                </td>
                <td className="py-3 text-right text-on-surface-variant">
                  {skill.purchases.toLocaleString()}
                </td>
                <td className="py-3 text-right text-on-surface-variant">
                  {skill.conversionRate.toFixed(1)}%
                </td>
                <td className="py-3 text-right text-on-surface-variant">
                  {skill.avgRating > 0 ? skill.avgRating.toFixed(1) : '-'}
                </td>
                <td className="py-3 text-right text-on-surface-variant">
                  {skill.downloadCount.toLocaleString()}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </Card>
  )
}
