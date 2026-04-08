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

export interface AuthUserResponse {
  id: string
  email: string
  nickname: string
  provider: 'EMAIL' | 'KAKAO' | 'GOOGLE'
  accessToken: string
  refreshToken: string
}

export type UserRole = 'USER' | 'CREATOR' | 'ADMIN'
export type UserTier = 'FREE' | 'PRO'
export type UserStatus = 'ACTIVE' | 'DEACTIVATED' | 'DELETED'

export interface UserProfile {
  id: string
  email: string
  nickname: string
  provider: 'EMAIL' | 'KAKAO' | 'GOOGLE'
  profileImageUrl: string | null
  bio: string | null
  domains: string[]
  reputationScore: number
  onboardingCompleted: boolean
  emailVerified: boolean
  role: UserRole
  tier: UserTier
  status: UserStatus
  createdAt: string
}

export interface PublicUserProfile {
  id: string
  nickname: string
  profileImageUrl: string | null
  domains: string[]
  reputationScore: number
  role: UserRole
  tier: UserTier
}

export interface UpdateProfileRequest {
  nickname?: string
  domains?: string[]
  profileImageUrl?: string
}
