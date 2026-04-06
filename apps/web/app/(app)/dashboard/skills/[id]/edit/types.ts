import type { Skill, SkillComponent, ComponentType, SkillLicense } from '@aicrafthub/shared'
import type { ParsedMetadata, ParsedComponent, ParseError } from '@/lib/skill-md-parser'

/** 메타데이터 폼 상태 */
export interface MetadataFormState {
  title: string
  description: string
  categoryId: string
  tags: string[]
  license: SkillLicense
  price: string
  previewContent: string
  thumbnailUrl: string
}

/** 편집기 전체 상태 */
export interface EditorState {
  skill: Skill | null
  skillMd: string
  components: SkillComponent[]
  parsedMeta: ParsedMetadata | null
  parsedComponents: ParsedComponent[]
  parseErrors: ParseError[]
  activeComponentTab: ComponentType
  isDirty: boolean
  isSaving: boolean
  lastSavedAt: string | null
  metadataForm: MetadataFormState
  syncSource: 'editor' | 'metadata' | 'component' | null
}

/** 편집기 액션 */
export type EditorAction =
  | { type: 'INIT_SKILL'; payload: { skill: Skill; components: SkillComponent[] } }
  | { type: 'UPDATE_SKILL_MD'; payload: string }
  | { type: 'UPDATE_METADATA_FIELD'; payload: { field: keyof MetadataFormState; value: string | string[] } }
  | { type: 'UPDATE_COMPONENT'; payload: { type: ComponentType; content: string } }
  | { type: 'SET_ACTIVE_TAB'; payload: ComponentType }
  | { type: 'SAVE_START' }
  | { type: 'SAVE_SUCCESS'; payload: string }
  | { type: 'SAVE_ERROR' }
