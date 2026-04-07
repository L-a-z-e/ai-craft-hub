/** 마켓 스킬 요약 (검색 결과용) */
export interface MarketSkill {
  id: string
  title: string
  description: string
  authorNickname: string | null
  categoryName: string | null
  tags: string[]
  version: string
  license: string
  avgRating: number
  reviewCount: number
  downloadCount: number
  price: number | null
  thumbnailUrl: string | null
  createdAt: string
}

/** 마켓 스킬 상세 */
export interface MarketSkillDetail {
  id: string
  title: string
  description: string
  authorId: string
  authorNickname: string | null
  categoryName: string | null
  tags: string[]
  version: string
  license: string
  skillMd: string | null
  qualityScore: QualityScoreData | null
  avgRating: number
  reviewCount: number
  downloadCount: number
  price: number | null
  thumbnailUrl: string | null
  createdAt: string
  updatedAt: string
}

/** 품질 점수 */
export interface QualityScoreData {
  score: number
  breakdown: Record<string, number>
}

/** 유사 스킬 */
export interface SimilarSkill {
  id: string
  title: string
  description: string
  authorNickname: string | null
  categoryName: string | null
  tags: string[]
  avgRating: number
  reviewCount: number
  thumbnailUrl: string | null
  similarity: number
}

/** 마켓 정렬 옵션 */
export type MarketSortOption = 'newest' | 'popular' | 'top_rated'

/** 마켓 검색 파라미터 */
export interface MarketSearchParams {
  q?: string
  categoryId?: string
  tags?: string
  license?: string
  sort?: MarketSortOption
  page?: number
  size?: number
}

/** 리뷰 */
export interface SkillReview {
  id: string
  skillId: string
  reviewerId: string
  reviewerNickname: string | null
  rating: number
  comment: string | null
  createdAt: string
  updatedAt: string
}

/** 리뷰 작성 요청 */
export interface CreateReviewRequest {
  rating: number
  comment?: string
}

/** 리뷰 수정 요청 */
export interface UpdateReviewRequest {
  rating: number
  comment?: string
}

/** 신고 사유 */
export type ReportReason = 'SPAM' | 'INAPPROPRIATE' | 'COPYRIGHT' | 'MISLEADING' | 'OTHER'

/** 신고 요청 */
export interface CreateReportRequest {
  skillId: string
  reason: ReportReason
  description?: string
}

/** 검색 자동완성 제안 */
export interface AutocompleteSuggestion {
  title: string
  skillId: string
}
