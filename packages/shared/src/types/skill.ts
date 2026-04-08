/** 스킬 상태 */
export type SkillStatus = 'DRAFT' | 'PUBLISHED' | 'ARCHIVED'

/** 컴포넌트 유형 */
export type ComponentType = 'PROMPT' | 'CONTEXT' | 'TOOL' | 'OUTPUT'

/** 라이선스 유형 */
export type SkillLicense =
  | 'FREE_OPEN'
  | 'FREE_NO_MODIFY'
  | 'FREE_NON_COMMERCIAL'
  | 'PAID_PERSONAL'
  | 'PAID_COMMERCIAL'
  | 'CUSTOM'

/** 버전 범프 유형 */
export type BumpType = 'MAJOR' | 'MINOR' | 'PATCH'

/** 스킬 전체 정보 */
export interface Skill {
  id: string
  authorId: string
  title: string
  description: string
  categoryId: string | null
  tags: string[]
  version: string
  status: SkillStatus
  license: SkillLicense
  skillMd: string | null
  qualityScore: QualityScore | null
  avgRating: number
  reviewCount: number
  downloadCount: number
  price: number | null
  previewContent: string | null
  thumbnailUrl: string | null
  createdAt: string
  updatedAt: string
}

/** 스킬 요약 (목록용) */
export interface SkillSummary {
  id: string
  title: string
  description: string
  status: SkillStatus
  version: string
  categoryName: string | null
  avgRating: number
  thumbnailUrl: string | null
  createdAt: string
  updatedAt: string
}

/** 스킬 컴포넌트 */
export interface SkillComponent {
  id: string
  type: ComponentType
  content: string
  orderIndex: number
}

/** 스킬 버전 */
export interface SkillVersion {
  id: string
  version: string
  changelog: string | null
  createdAt: string
}

/** 품질 점수 */
export interface QualityScore {
  score: number
  breakdown: Record<string, number>
}

/** 스킬 통계 (skill_stats 테이블) */
export interface SkillStats {
  skillId: string
  downloadCount: number
  viewCount: number
  purchaseCount: number
  avgRating: number
  reviewCount: number
  updatedAt: string
}

/** 카테고리 */
export interface Category {
  id: string
  name: string
  slug: string
  description: string | null
  parentId: string | null
  orderIndex: number
}

/** 스킬 생성 요청 */
export interface CreateSkillRequest {
  title: string
  description: string
  categoryId?: string
  tags?: string[]
  license: SkillLicense
  price?: number
  previewContent?: string
  templateType?: string
}

/** 스킬 수정 요청 */
export interface UpdateSkillRequest {
  title?: string
  description?: string
  categoryId?: string
  tags?: string[]
  license?: SkillLicense
  price?: number
  previewContent?: string
  thumbnailUrl?: string
  skillMd?: string
}

/** 버전 생성 요청 */
export interface CreateVersionRequest {
  changelog?: string
  bumpType: BumpType
}

/** SKILL.md import 요청 */
export interface ImportSkillMdRequest {
  content: string
}

/** 컴포넌트 생성 요청 */
export interface CreateComponentRequest {
  type: ComponentType
  content: string
  orderIndex?: number
}

/** 컴포넌트 수정 요청 */
export interface UpdateComponentRequest {
  content?: string
  orderIndex?: number
}

/** 업로드 URL 생성 요청 */
export interface GenerateUploadUrlRequest {
  fileName: string
  contentType: string
  fileSize: number
}

/** 업로드 URL 응답 */
export interface UploadUrlResponse {
  uploadUrl: string
  fileUrl: string
  expiresInSeconds: number
}

/** SKILL.md export 응답 */
export interface ExportResponse {
  content: string
  fileName: string
}
