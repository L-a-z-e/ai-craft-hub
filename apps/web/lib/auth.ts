import type { LoginRequest, RegisterRequest, UserProfile, UpdateProfileRequest } from '@aicrafthub/shared'
import { api } from './api'

interface AuthUserResponse {
  id: string
  email: string
  nickname: string
  provider: string
}

export const authApi = {
  login: (data: LoginRequest) =>
    api.post<AuthUserResponse>('/api/v1/auth/login', data),

  register: (data: RegisterRequest) =>
    api.post<AuthUserResponse>('/api/v1/auth/register', data),

  refresh: () =>
    api.post<AuthUserResponse>('/api/v1/auth/refresh'),

  logout: () =>
    api.post<void>('/api/v1/auth/logout'),
}

export const userApi = {
  getMyProfile: () =>
    api.get<UserProfile>('/api/v1/users/me'),

  updateProfile: (data: UpdateProfileRequest) =>
    api.put<UserProfile>('/api/v1/users/me', data),
}
