/** Harness 요약 */
export interface HarnessSummary {
  id: string
  creatorId: string
  creatorNickname: string | null
  name: string
  description: string | null
  isPublic: boolean
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'
  skillCount: number
  createdAt: string
  updatedAt: string
}

/** Harness 스킬 바인딩 */
export interface HarnessSkillBinding {
  skillId: string
  skillTitle: string | null
  orderIndex: number
  configuration: Record<string, unknown>
}

/** Harness 상세 */
export interface HarnessDetail {
  id: string
  creatorId: string
  creatorNickname: string | null
  name: string
  description: string | null
  isPublic: boolean
  status: 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'
  skills: HarnessSkillBinding[]
  createdAt: string
  updatedAt: string
}

/** 실험 변형 */
export interface ExperimentVariant {
  id: string
  skillId: string
  skillTitle: string | null
  variantLabel: 'A' | 'B'
  trafficPercentage: number
}

/** 실험 결과 */
export interface ExperimentResult {
  id: string
  creatorId: string
  name: string
  description: string | null
  status: 'DRAFT' | 'RUNNING' | 'COMPLETED' | 'CANCELLED'
  variants: ExperimentVariant[]
  winnerVariantId: string | null
  startedAt: string | null
  endedAt: string | null
  createdAt: string
  updatedAt: string
}

/** 변형별 메트릭 */
export interface VariantMetrics {
  variantId: string
  variantLabel: string
  impressions: number
  purchases: number
  conversionRate: number
}

/** 실험 메트릭 */
export interface ExperimentMetrics {
  experimentId: string
  variantA: VariantMetrics
  variantB: VariantMetrics
}

/** 변형 배정 결과 */
export interface VariantAssignment {
  variantId: string
  variantLabel: string
  skillId: string
}

/** 호환성 쌍 */
export interface CompatibilityPair {
  skillA: string
  skillB: string
  score: number
  reason: string
}

/** 조합 분석 결과 */
export interface CompositionAnalysis {
  synergyScore: number
  compatibility: CompatibilityPair[]
  suggestedOrdering: string[]
  usageTips: string[]
}

/** 워터마크 적용 결과 */
export interface WatermarkedContent {
  purchaseId: string
  watermarkedContent: string
  watermarkHash: string
}

/** 워터마크 검증 결과 */
export interface WatermarkVerification {
  found: boolean
  buyerId: string | null
  buyerNickname: string | null
  skillId: string | null
  purchasedAt: string | null
  confidence: number
}
