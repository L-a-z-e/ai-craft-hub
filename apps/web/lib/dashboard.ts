import { api } from './api'
import type {
  DashboardSummary,
  RevenueTrendPoint,
  SkillPerformance,
} from '@aicrafthub/shared'
import type { PageResponse, Settlement } from '@aicrafthub/shared'

export const dashboardApi = {
  getSummary: () =>
    api.get<DashboardSummary>('/api/v1/dashboard/summary'),

  getRevenueTrend: (days: number = 30) =>
    api.get<RevenueTrendPoint[]>(`/api/v1/dashboard/revenue?days=${days}`),

  getSkillPerformance: () =>
    api.get<SkillPerformance[]>('/api/v1/dashboard/skills/performance'),

  getSettlements: (page: number = 0, size: number = 20) =>
    api.get<PageResponse<Settlement>>(
      `/api/v1/payments/settlements?page=${page}&size=${size}`,
    ),
}
