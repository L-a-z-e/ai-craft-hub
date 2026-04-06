import type { ApiResponse } from '@aicrafthub/shared'
import { API_BASE } from './config'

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

async function request<T>(
  path: string,
  options: RequestInit = {},
): Promise<T> {
  const url = `${API_BASE}${path}`

  // 1단계: 네트워크 요청 — 오프라인, DNS 실패, 타임아웃
  let res: Response
  try {
    res = await fetch(url, {
      ...options,
      credentials: 'include',
      headers: {
        'Content-Type': 'application/json',
        ...((options.headers as Record<string, string>) || {}),
      },
    })
  } catch {
    throw new ApiError('NETWORK_ERROR', '서버에 연결할 수 없습니다', 0)
  }

  // 2단계: 204 No Content — body 없이 성공
  if (res.status === 204) {
    return undefined as T
  }

  // 3단계: 응답 파싱 — 서버가 HTML/텍스트를 보낸 경우 (500 에러 페이지 등)
  let body: ApiResponse<T>
  try {
    body = await res.json()
  } catch {
    throw new ApiError('PARSE_ERROR', `서버 오류 (${res.status})`, res.status)
  }

  // 4단계: 비즈니스 에러 — JSON은 정상이지만 success: false
  if (!body.success || body.error) {
    throw new ApiError(
      body.error?.code || 'UNKNOWN',
      body.error?.message || '오류가 발생했습니다',
      res.status,
    )
  }

  if (body.data === undefined || body.data === null) {
    throw new ApiError('NO_DATA', '응답 데이터가 없습니다', res.status)
  }
  return body.data
}

export const api = {
  get: <T>(path: string) => request<T>(path),
  post: <T>(path: string, data?: unknown) =>
    request<T>(path, { method: 'POST', body: data ? JSON.stringify(data) : undefined }),
  put: <T>(path: string, data?: unknown) =>
    request<T>(path, { method: 'PUT', body: data ? JSON.stringify(data) : undefined }),
  patch: <T>(path: string, data?: unknown) =>
    request<T>(path, { method: 'PATCH', body: data ? JSON.stringify(data) : undefined }),
  delete: <T>(path: string) => request<T>(path, { method: 'DELETE' }),
}
