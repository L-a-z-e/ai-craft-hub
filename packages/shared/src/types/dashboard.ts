export interface DashboardSummary {
  totalRevenue: number
  totalSales: number
  totalDownloads: number
  revenueChangePercent: number
  salesChangePercent: number
}

export interface SkillPerformance {
  skillId: string
  title: string
  views: number
  purchases: number
  conversionRate: number
  avgRating: number
  downloadCount: number
}

export interface RevenueTrendPoint {
  date: string
  revenue: number
  sales: number
}
