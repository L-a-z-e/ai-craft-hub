import { parseSkillMd, buildSkillMd } from '@/lib/skill-md-parser'
import type { SkillLicense } from '@aicrafthub/shared'
import type { EditorState, EditorAction, MetadataFormState } from './types'

const VALID_LICENSES: readonly string[] = [
  'FREE_OPEN', 'FREE_NO_MODIFY', 'FREE_NON_COMMERCIAL',
  'PAID_PERSONAL', 'PAID_COMMERCIAL', 'CUSTOM',
]

function isValidLicense(value: unknown): value is SkillLicense {
  return typeof value === 'string' && VALID_LICENSES.includes(value)
}

/** 편집기 초기 상태 */
export const initialEditorState: EditorState = {
  skill: null,
  skillMd: '',
  components: [],
  parsedMeta: null,
  parsedComponents: [],
  parseErrors: [],
  activeComponentTab: 'PROMPT',
  isDirty: false,
  isSaving: false,
  lastSavedAt: null,
  metadataForm: {
    title: '',
    description: '',
    categoryId: '',
    tags: [],
    license: 'FREE_OPEN',
    price: '',
    previewContent: '',
    thumbnailUrl: '',
  },
  syncSource: null,
}

/**
 * 편집기 리듀서
 *
 * 양방향 동기화 핵심 로직:
 * - UPDATE_SKILL_MD: 에디터 편집 → 메타데이터/컴포넌트 파싱 갱신
 * - UPDATE_METADATA_FIELD: 메타데이터 폼 → SKILL.md 재구성
 * - UPDATE_COMPONENT: 컴포넌트 탭 → SKILL.md 재구성
 *
 * syncSource로 무한루프를 방지한다:
 * metadata/component 변경 → skillMd 재구성 → UPDATE_SKILL_MD가 다시 호출되면
 * syncSource가 null이 아니므로 파싱만 하고 재구성하지 않는다.
 */
export function editorReducer(state: EditorState, action: EditorAction): EditorState {
  switch (action.type) {
    case 'INIT_SKILL': {
      const { skill, components } = action.payload
      const rawMd = skill.skillMd || ''
      const parsed = parseSkillMd(rawMd)

      return {
        ...state,
        skill,
        skillMd: rawMd,
        components,
        parsedMeta: parsed.metadata,
        parsedComponents: parsed.components,
        parseErrors: parsed.errors,
        isDirty: false,
        metadataForm: {
          title: skill.title,
          description: skill.description,
          categoryId: skill.categoryId || '',
          tags: skill.tags,
          license: skill.license,
          price: skill.price != null ? String(skill.price) : '',
          previewContent: skill.previewContent || '',
          thumbnailUrl: skill.thumbnailUrl || '',
        },
        syncSource: null,
      }
    }

    case 'UPDATE_SKILL_MD': {
      const parsed = parseSkillMd(action.payload)

      // syncSource가 설정되어 있으면 다른 소스에서 재구성된 것
      // 파싱만 하고 syncSource를 리셋
      if (state.syncSource !== null) {
        return {
          ...state,
          skillMd: action.payload,
          parsedMeta: parsed.metadata,
          parsedComponents: parsed.components,
          parseErrors: parsed.errors,
          syncSource: null,
        }
      }

      // 에디터에서 직접 편집 — 메타데이터 폼도 동기화
      return {
        ...state,
        skillMd: action.payload,
        parsedMeta: parsed.metadata,
        parsedComponents: parsed.components,
        parseErrors: parsed.errors,
        isDirty: true,
        syncSource: 'editor',
        metadataForm: {
          ...state.metadataForm,
          title: parsed.metadata.name || state.metadataForm.title,
          description: parsed.metadata.description || state.metadataForm.description,
          tags: parsed.metadata.tags.length > 0 ? parsed.metadata.tags : state.metadataForm.tags,
          license: isValidLicense(parsed.metadata.license) ? parsed.metadata.license : state.metadataForm.license,
        },
      }
    }

    case 'UPDATE_METADATA_FIELD': {
      const { field, value } = action.payload
      const newForm: MetadataFormState = {
        ...state.metadataForm,
        [field]: value,
      }

      // 메타데이터 폼 → parsedMeta 동기화 후 skillMd 재구성
      const newParsedMeta = state.parsedMeta
        ? {
            ...state.parsedMeta,
            name: newForm.title,
            description: newForm.description,
            license: newForm.license,
            tags: newForm.tags,
            category: newForm.categoryId,
          }
        : null

      const newSkillMd = buildSkillMd(
        newParsedMeta || {
          name: newForm.title,
          description: newForm.description,
          license: newForm.license,
          tags: newForm.tags,
          category: newForm.categoryId,
        },
        state.parsedComponents,
      )

      return {
        ...state,
        metadataForm: newForm,
        parsedMeta: newParsedMeta,
        skillMd: newSkillMd,
        isDirty: true,
        syncSource: 'metadata',
      }
    }

    case 'UPDATE_COMPONENT': {
      const { type, content } = action.payload

      // 해당 type의 컴포넌트를 교체하거나 추가
      const existingIndex = state.parsedComponents.findIndex((c) => c.type === type)
      const newComponents = [...state.parsedComponents]
      if (existingIndex >= 0) {
        newComponents[existingIndex] = { type, content }
      } else {
        newComponents.push({ type, content })
      }

      const newSkillMd = buildSkillMd(
        state.parsedMeta || {},
        newComponents,
      )

      return {
        ...state,
        parsedComponents: newComponents,
        skillMd: newSkillMd,
        isDirty: true,
        syncSource: 'component',
      }
    }

    case 'SET_ACTIVE_TAB': {
      return { ...state, activeComponentTab: action.payload }
    }

    case 'SAVE_START': {
      return { ...state, isSaving: true }
    }

    case 'SAVE_SUCCESS': {
      return {
        ...state,
        isSaving: false,
        isDirty: false,
        lastSavedAt: action.payload,
      }
    }

    case 'SAVE_ERROR': {
      return { ...state, isSaving: false }
    }

    default:
      return state
  }
}
