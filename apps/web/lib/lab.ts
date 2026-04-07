import type {
  CompositionAnalysis,
  ExperimentMetrics,
  ExperimentResult,
  HarnessDetail,
  HarnessSummary,
  PageResponse,
  VariantAssignment,
  WatermarkedContent,
  WatermarkVerification,
} from '@aicrafthub/shared'
import { api } from './api'

export const harnessApi = {
  create: (data: { name: string; description?: string }) =>
    api.post<HarnessSummary>('/api/v1/lab/harnesses', data),

  listPublic: (page = 0, size = 20) =>
    api.get<PageResponse<HarnessSummary>>(
      `/api/v1/lab/harnesses?page=${page}&size=${size}`,
    ),

  listMine: (page = 0, size = 20) =>
    api.get<PageResponse<HarnessSummary>>(
      `/api/v1/lab/harnesses/mine?page=${page}&size=${size}`,
    ),

  getById: (id: string) =>
    api.get<HarnessDetail>(`/api/v1/lab/harnesses/${id}`),

  update: (id: string, data: { name: string; description?: string }) =>
    api.put<HarnessSummary>(`/api/v1/lab/harnesses/${id}`, data),

  addSkill: (id: string, data: { skillId: string; orderIndex: number; configuration?: Record<string, unknown> }) =>
    api.post<HarnessDetail>(`/api/v1/lab/harnesses/${id}/skills`, data),

  removeSkill: (id: string, skillId: string) =>
    api.delete<HarnessDetail>(`/api/v1/lab/harnesses/${id}/skills/${skillId}`),

  publish: (id: string) =>
    api.post<HarnessSummary>(`/api/v1/lab/harnesses/${id}/publish`),

  remove: (id: string) =>
    api.delete<void>(`/api/v1/lab/harnesses/${id}`),
}

export const experimentApi = {
  create: (data: {
    name: string
    description?: string
    variantASkillId: string
    variantBSkillId: string
    trafficPercentageA?: number
  }) =>
    api.post<ExperimentResult>('/api/v1/lab/experiments', data),

  listMine: (page = 0, size = 20) =>
    api.get<PageResponse<ExperimentResult>>(
      `/api/v1/lab/experiments/mine?page=${page}&size=${size}`,
    ),

  getById: (id: string) =>
    api.get<ExperimentResult>(`/api/v1/lab/experiments/${id}`),

  getMetrics: (id: string) =>
    api.get<ExperimentMetrics>(`/api/v1/lab/experiments/${id}/metrics`),

  start: (id: string) =>
    api.post<ExperimentResult>(`/api/v1/lab/experiments/${id}/start`),

  complete: (id: string, winnerVariantId: string) =>
    api.post<ExperimentResult>(`/api/v1/lab/experiments/${id}/complete`, { winnerVariantId }),

  cancel: (id: string) =>
    api.post<ExperimentResult>(`/api/v1/lab/experiments/${id}/cancel`),

  assignVariant: (id: string) =>
    api.get<VariantAssignment>(`/api/v1/lab/experiments/${id}/assign`),
}

export const compositionApi = {
  analyze: (skillIds: string[]) =>
    api.post<CompositionAnalysis>('/api/v1/lab/composition/analyze', { skillIds }),
}

export const watermarkApi = {
  apply: (purchaseId: string, content: string) =>
    api.post<WatermarkedContent>('/api/v1/lab/watermark/apply', { purchaseId, content }),

  verify: (content: string) =>
    api.post<WatermarkVerification>('/api/v1/lab/watermark/verify', { content }),
}
