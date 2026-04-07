import type {
  AutocompleteSuggestion,
  CreateReportRequest,
  CreateReviewRequest,
  MarketSearchParams,
  MarketSkill,
  MarketSkillDetail,
  PageResponse,
  SimilarSkill,
  SkillReview,
  UpdateReviewRequest,
} from '@aicrafthub/shared'
import { api } from './api'

export const marketApi = {
  search: (params?: MarketSearchParams) => {
    const query = new URLSearchParams()
    if (params?.q) query.set('q', params.q)
    if (params?.categoryId) query.set('categoryId', params.categoryId)
    if (params?.tags) query.set('tags', params.tags)
    if (params?.license) query.set('license', params.license)
    if (params?.sort) query.set('sort', params.sort)
    if (params?.page != null) query.set('page', String(params.page))
    if (params?.size != null) query.set('size', String(params.size))
    const qs = query.toString()
    return api.get<PageResponse<MarketSkill>>(`/api/v1/market/skills${qs ? `?${qs}` : ''}`)
  },

  getById: (id: string) => api.get<MarketSkillDetail>(`/api/v1/market/skills/${id}`),

  getSimilar: (id: string, limit = 5) =>
    api.get<SimilarSkill[]>(`/api/v1/market/skills/${id}/similar?limit=${limit}`),

  autocomplete: (q: string, limit = 5) =>
    api.get<AutocompleteSuggestion[]>(
      `/api/v1/market/skills/autocomplete?q=${encodeURIComponent(q)}&limit=${limit}`,
    ),
}

export const reviewApi = {
  getBySkillId: (skillId: string, page = 0, size = 20) =>
    api.get<PageResponse<SkillReview>>(
      `/api/v1/skills/${skillId}/reviews?page=${page}&size=${size}`,
    ),

  create: (skillId: string, data: CreateReviewRequest) =>
    api.post<SkillReview>(`/api/v1/skills/${skillId}/reviews`, data),

  update: (skillId: string, reviewId: string, data: UpdateReviewRequest) =>
    api.put<SkillReview>(`/api/v1/skills/${skillId}/reviews/${reviewId}`, data),

  delete: (skillId: string, reviewId: string) =>
    api.delete<void>(`/api/v1/skills/${skillId}/reviews/${reviewId}`),
}

export const reportApi = {
  create: (data: CreateReportRequest) => api.post<void>('/api/v1/reports', data),
}
