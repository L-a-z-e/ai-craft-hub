import * as SecureStore from 'expo-secure-store'
import { API_BASE } from './config'
import type { ApiResponse } from '@aicrafthub/shared'

export class ApiError extends Error {
  constructor(
    public code: string,
    message: string,
    public status: number,
  ) {
    super(message)
    this.name = 'ApiError'
  }
}

// refresh 제외 경로 — 무한 루프 방지
const AUTH_PATHS = [
  '/api/v1/auth/login',
  '/api/v1/auth/register',
  '/api/v1/auth/refresh',
]

// 동시 401 발생 시 refresh를 한 번만 실행하기 위한 공유 promise
let refreshPromise: Promise<boolean> | null = null

async function refreshTokens(): Promise<boolean> {
  try {
    const refreshToken = await SecureStore.getItemAsync('refresh_token')
    if (!refreshToken) return false

    const res = await fetch(`${API_BASE}/api/v1/auth/refresh`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'X-Client-Type': 'mobile',
      },
      body: JSON.stringify({ refreshToken }),
    })

    if (!res.ok) return false

    const json: ApiResponse<{ accessToken: string; refreshToken: string }> =
      await res.json()
    if (!json.success || !json.data) return false

    await SecureStore.setItemAsync('access_token', json.data.accessToken)
    await SecureStore.setItemAsync('refresh_token', json.data.refreshToken)
    return true
  } catch {
    return false
  }
}

async function handleTokenRefresh(): Promise<boolean> {
  if (refreshPromise) return refreshPromise

  refreshPromise = refreshTokens().finally(() => {
    refreshPromise = null
  })
  return refreshPromise
}

async function clearTokens(): Promise<void> {
  await SecureStore.deleteItemAsync('access_token')
  await SecureStore.deleteItemAsync('refresh_token')
}

async function executeRequest<T>(
  path: string,
  options: RequestInit,
): Promise<{ response: Response; data: T | undefined }> {
  const token = await SecureStore.getItemAsync('access_token')

  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    'X-Client-Type': 'mobile',
    ...(token ? { Authorization: `Bearer ${token}` } : {}),
    ...((options.headers as Record<string, string>) || {}),
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  })

  if (res.status === 204) return { response: res, data: undefined }

  if (!res.ok) {
    return { response: res, data: undefined }
  }

  const json: ApiResponse<T> = await res.json()
  if (!json.success) {
    const body = json as ApiResponse<T>
    throw new ApiError(
      body.error?.code ?? 'UNKNOWN',
      body.error?.message ?? 'Request failed',
      res.status,
    )
  }

  return { response: res, data: json.data as T }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const { response: res, data } = await executeRequest<T>(path, options)

  if (res.status === 204) return undefined as T

  if (res.ok) return data as T

  // 401이고, auth 경로가 아닌 경우에만 refresh 시도
  if (res.status === 401 && !AUTH_PATHS.includes(path)) {
    const refreshed = await handleTokenRefresh()
    if (refreshed) {
      // 새 토큰으로 원래 요청 재시도
      const { response: retryRes, data: retryData } =
        await executeRequest<T>(path, options)

      if (retryRes.status === 204) return undefined as T

      if (retryRes.ok) return retryData as T

      const retryBody = await retryRes.json().catch(() => ({}))
      throw new ApiError(
        retryBody.error?.code ?? 'UNKNOWN',
        retryBody.error?.message ?? `HTTP ${retryRes.status}`,
        retryRes.status,
      )
    }

    // refresh 실패 — 토큰 삭제
    await clearTokens()
  }

  const body = await res.json().catch(() => ({}))
  throw new ApiError(
    body.error?.code ?? 'UNKNOWN',
    body.error?.message ?? `HTTP ${res.status}`,
    res.status,
  )
}

export const api = {
  get: <T>(path: string) => request<T>(path),
  post: <T>(path: string, data?: unknown) =>
    request<T>(path, {
      method: 'POST',
      body: data ? JSON.stringify(data) : undefined,
    }),
  put: <T>(path: string, data?: unknown) =>
    request<T>(path, {
      method: 'PUT',
      body: data ? JSON.stringify(data) : undefined,
    }),
  patch: <T>(path: string, data?: unknown) =>
    request<T>(path, {
      method: 'PATCH',
      body: data != null ? JSON.stringify(data) : undefined,
    }),
  delete: <T>(path: string) =>
    request<T>(path, { method: 'DELETE' }),
}
