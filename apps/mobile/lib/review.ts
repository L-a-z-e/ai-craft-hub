import { api } from './api'
import type {
  PageResponse,
  SkillReview,
  CreateReviewRequest,
} from '@aicrafthub/shared'

export const reviewApi = {
  getBySkillId: (skillId: string, page = 0, size = 10) =>
    api.get<PageResponse<SkillReview>>(
      `/api/v1/market/skills/${skillId}/reviews?page=${page}&size=${size}`,
    ),
  create: (skillId: string, data: CreateReviewRequest) =>
    api.post<SkillReview>(
      `/api/v1/market/skills/${skillId}/reviews`,
      data,
    ),
}
