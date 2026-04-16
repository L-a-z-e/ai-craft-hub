// 브라우저 → same-origin proxy (Next.js rewrites), 서버사이드 → 직접 연결
export const API_BASE = typeof window !== 'undefined'
  ? ''
  : (process.env.INTERNAL_API_URL ?? process.env.NEXT_PUBLIC_API_URL ?? 'http://localhost:8080')

export function getOAuthUrl(provider: 'kakao' | 'google'): string {
  return `${API_BASE}/oauth2/authorization/${provider}`
}
