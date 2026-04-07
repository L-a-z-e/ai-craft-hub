import { api } from './api'
import type { UserProfile } from '@aicrafthub/shared'

export const userApi = {
  getMyProfile: () => api.get<UserProfile>('/api/v1/users/me'),
  updateProfile: (data: { nickname?: string; domains?: string[] }) =>
    api.put<UserProfile>('/api/v1/users/me', data),
}
