import { createContext, useCallback, useEffect, useState } from 'react'
import type { ReactNode } from 'react'
import * as SecureStore from 'expo-secure-store'
import { api, ApiError } from './api'
import type { UserProfile, LoginRequest, RegisterRequest, AuthUserResponse } from '@aicrafthub/shared'

export interface AuthContextType {
  user: UserProfile | null
  isLoading: boolean
  isAuthenticated: boolean
  login: (data: LoginRequest) => Promise<void>
  register: (data: RegisterRequest) => Promise<void>
  logout: () => Promise<void>
  refreshUser: () => Promise<void>
}

export const AuthContext = createContext<AuthContextType | null>(null)

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<UserProfile | null>(null)
  const [isLoading, setIsLoading] = useState(true)

  const storeTokens = useCallback(async (accessToken: string, refreshToken: string) => {
    await SecureStore.setItemAsync('access_token', accessToken)
    await SecureStore.setItemAsync('refresh_token', refreshToken)
  }, [])

  const clearTokens = useCallback(async () => {
    await SecureStore.deleteItemAsync('access_token')
    await SecureStore.deleteItemAsync('refresh_token')
  }, [])

  const refreshUser = useCallback(async () => {
    try {
      const profile = await api.get<UserProfile>('/api/v1/users/me')
      setUser(profile)
    } catch {
      setUser(null)
    }
  }, [])

  const login = useCallback(async (data: LoginRequest) => {
    const result = await api.post<AuthUserResponse>('/api/v1/auth/login', data)
    await storeTokens(result.accessToken, result.refreshToken)
    await refreshUser()
  }, [storeTokens, refreshUser])

  const register = useCallback(async (data: RegisterRequest) => {
    const result = await api.post<AuthUserResponse>('/api/v1/auth/register', data)
    await storeTokens(result.accessToken, result.refreshToken)
    await refreshUser()
  }, [storeTokens, refreshUser])

  const logout = useCallback(async () => {
    try {
      const refreshToken = await SecureStore.getItemAsync('refresh_token')
      await api.post('/api/v1/auth/logout', { refreshToken })
    } catch {
      // 서버 로그아웃 실패해도 로컬 토큰은 삭제
    }
    await clearTokens()
    setUser(null)
  }, [clearTokens])

  // 앱 시작 시 토큰 확인 + 자동 갱신
  useEffect(() => {
    const init = async () => {
      const token = await SecureStore.getItemAsync('access_token')
      if (token) {
        try {
          await refreshUser()
        } catch (e) {
          if (e instanceof ApiError && e.status === 401) {
            // access token 만료 시 refresh 시도
            const refreshToken = await SecureStore.getItemAsync('refresh_token')
            if (refreshToken) {
              try {
                const result = await api.post<AuthUserResponse>('/api/v1/auth/refresh', { refreshToken })
                await storeTokens(result.accessToken, result.refreshToken)
                await refreshUser()
              } catch {
                await clearTokens()
              }
            }
          }
        }
      }
      setIsLoading(false)
    }
    init()
  }, [refreshUser, storeTokens, clearTokens])

  return (
    <AuthContext.Provider value={{
      user,
      isLoading,
      isAuthenticated: user !== null,
      login,
      register,
      logout,
      refreshUser,
    }}>
      {children}
    </AuthContext.Provider>
  )
}
