export interface LoginRequest {
  email: string
  password: string
}

export interface RegisterRequest {
  email: string
  password: string
  nickname: string
}

export interface TokenResponse {
  accessToken: string
  refreshToken: string
}

export interface RefreshRequest {
  refreshToken: string
}

export interface UserProfile {
  id: string
  email: string
  nickname: string
  provider: 'EMAIL' | 'KAKAO' | 'GOOGLE'
  profileImageUrl: string | null
  domains: string[]
  reputationScore: number
  onboardingCompleted: boolean
  emailVerified: boolean
  createdAt: string
}

export interface PublicUserProfile {
  id: string
  nickname: string
  profileImageUrl: string | null
  domains: string[]
  reputationScore: number
}

export interface UpdateProfileRequest {
  nickname?: string
  domains?: string[]
  profileImageUrl?: string
}
