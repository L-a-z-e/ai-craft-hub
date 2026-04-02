import type { ApiResponse } from '@aicrafthub/shared'

const API_BASE = process.env.INTERNAL_API_URL ?? process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080'

/**
 * 서버사이드 전용 API 클라이언트. RSC/ISR에서 사용한다.
 * 쿠키 미전달 — 공개 API(인증 불필요)에만 사용.
 */
export async function serverFetch<T>(
  path: string,
  revalidate?: number,
): Promise<T | null> {
  try {
    const res = await fetch(`${API_BASE}${path}`, {
      next: { revalidate: revalidate ?? 60 },
    })
    if (!res.ok) return null

    const body: ApiResponse<T> = await res.json()
    if (!body.success) return null

    if (body.data === undefined || body.data === null) return null
    return body.data
  } catch {
    return null
  }
}
