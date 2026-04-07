'use client'

import { useState, useEffect, useCallback } from 'react'
import { Tabs } from '@/components/ui/Tabs'
import DashboardSummaryCards from './components/DashboardSummaryCards'
import RevenueTrendChart from './components/RevenueTrendChart'
import SkillPerformanceTable from './components/SkillPerformanceTable'
import { dashboardApi } from '@/lib/dashboard'
import type { DashboardSummary, RevenueTrendPoint, SkillPerformance } from '@aicrafthub/shared'

const TABS = [
  { key: 'overview', label: '개요' },
  { key: 'revenue', label: '수익' },
  { key: 'skills', label: '스킬' },
]

export default function AnalyticsPage() {
  const [activeTab, setActiveTab] = useState('overview')
  const [summary, setSummary] = useState<DashboardSummary | null>(null)
  const [revenueTrend, setRevenueTrend] = useState<RevenueTrendPoint[]>([])
  const [skillPerformance, setSkillPerformance] = useState<SkillPerformance[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  const loadData = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const [summaryData, trendData, perfData] = await Promise.all([
        dashboardApi.getSummary(),
        dashboardApi.getRevenueTrend(30),
        dashboardApi.getSkillPerformance(),
      ])
      setSummary(summaryData)
      setRevenueTrend(trendData)
      setSkillPerformance(perfData)
    } catch {
      setError('데이터를 불러오는 데 실패했습니다')
    } finally {
      setLoading(false)
    }
  }, [])

  useEffect(() => {
    loadData()
  }, [loadData])

  if (loading) {
    return (
      <div className="flex justify-center items-center min-h-[400px]">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary" />
      </div>
    )
  }

  if (error) {
    return (
      <div className="max-w-4xl mx-auto">
        <div className="rounded-lg bg-error/10 p-4 text-error text-sm">
          {error}
          <button onClick={loadData} className="ml-3 underline">다시 시도</button>
        </div>
      </div>
    )
  }

  return (
    <div className="max-w-4xl mx-auto space-y-6">
      <h1 className="text-2xl font-bold text-on-surface">창작자 분석</h1>

      <Tabs tabs={TABS} activeTab={activeTab} onTabChange={setActiveTab} />

      {activeTab === 'overview' && summary && (
        <div className="space-y-6">
          <DashboardSummaryCards summary={summary} />
          <RevenueTrendChart data={revenueTrend} />
          <SkillPerformanceTable skills={skillPerformance} />
        </div>
      )}

      {activeTab === 'revenue' && (
        <div className="space-y-6">
          {summary && <DashboardSummaryCards summary={summary} />}
          <RevenueTrendChart data={revenueTrend} />
        </div>
      )}

      {activeTab === 'skills' && (
        <SkillPerformanceTable skills={skillPerformance} />
      )}
    </div>
  )
}
