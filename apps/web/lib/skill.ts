import type {
  Category,
  CreateComponentRequest,
  CreateSkillRequest,
  CreateVersionRequest,
  ExportResponse,
  GenerateUploadUrlRequest,
  ImportSkillMdRequest,
  PageResponse,
  Skill,
  SkillComponent,
  SkillSummary,
  SkillVersion,
  UpdateComponentRequest,
  UpdateSkillRequest,
  UploadUrlResponse,
} from '@aicrafthub/shared'
import { api } from './api'

export const skillApi = {
  create: (data: CreateSkillRequest) =>
    api.post<Skill>('/api/v1/skills', data),

  getMySkills: (params?: { status?: string; page?: number; size?: number }) => {
    const query = new URLSearchParams()
    if (params?.status) query.set('status', params.status)
    if (params?.page != null) query.set('page', String(params.page))
    if (params?.size != null) query.set('size', String(params.size))
    const qs = query.toString()
    return api.get<PageResponse<SkillSummary>>(`/api/v1/skills/me${qs ? `?${qs}` : ''}`)
  },

  getById: (id: string) =>
    api.get<Skill>(`/api/v1/skills/${id}`),

  getForEdit: (id: string) =>
    api.get<Skill>(`/api/v1/skills/${id}/edit`),

  update: (id: string, data: UpdateSkillRequest) =>
    api.put<Skill>(`/api/v1/skills/${id}`, data),

  updateSkillMd: (id: string, content: string) =>
    api.put<Skill>(`/api/v1/skills/${id}/skill-md`, { content }),

  publish: (id: string) =>
    api.post<Skill>(`/api/v1/skills/${id}/publish`),

  archive: (id: string) =>
    api.post<Skill>(`/api/v1/skills/${id}/archive`),

  getVersions: (id: string) =>
    api.get<SkillVersion[]>(`/api/v1/skills/${id}/versions`),

  createVersion: (id: string, data: CreateVersionRequest) =>
    api.post<SkillVersion>(`/api/v1/skills/${id}/versions`, data),

  importSkillMd: (data: ImportSkillMdRequest) =>
    api.post<Skill>('/api/v1/skills/import', data),

  exportSkillMd: (id: string) =>
    api.get<ExportResponse>(`/api/v1/skills/${id}/export`),
}

export const componentApi = {
  getAll: (skillId: string) =>
    api.get<SkillComponent[]>(`/api/v1/skills/${skillId}/components`),

  create: (skillId: string, data: CreateComponentRequest) =>
    api.post<SkillComponent>(`/api/v1/skills/${skillId}/components`, data),

  update: (skillId: string, componentId: string, data: UpdateComponentRequest) =>
    api.put<SkillComponent>(`/api/v1/skills/${skillId}/components/${componentId}`, data),

  delete: (skillId: string, componentId: string) =>
    api.delete(`/api/v1/skills/${skillId}/components/${componentId}`),
}

export const categoryApi = {
  getAll: () =>
    api.get<Category[]>('/api/v1/categories'),
}

export const fileApi = {
  getUploadUrl: (data: GenerateUploadUrlRequest) =>
    api.post<UploadUrlResponse>('/api/v1/files/upload-url', data),
}
