import { api } from './api'
import type {
  MarketSkill,
  MarketSkillDetail,
  MarketSearchParams,
  PageResponse,
  SimilarSkill,
} from '@aicrafthub/shared'

export const marketApi = {
  search: (params?: MarketSearchParams) => {
    const query = new URLSearchParams()
    if (params?.q) query.set('q', params.q)
    if (params?.categoryId) query.set('categoryId', params.categoryId)
    if (params?.sort) query.set('sort', params.sort)
    if (params?.page != null) query.set('page', String(params.page))
    if (params?.size != null) query.set('size', String(params.size))
    const qs = query.toString()
    return api.get<PageResponse<MarketSkill>>(
      `/api/v1/market/skills${qs ? `?${qs}` : ''}`,
    )
  },
  getById: (id: string) =>
    api.get<MarketSkillDetail>(`/api/v1/market/skills/${id}`),
  getSimilar: (id: string) =>
    api.get<SimilarSkill[]>(`/api/v1/market/skills/${id}/similar`),
}
