import { type NextRequest } from 'next/server'

const BACKEND_URL = process.env.INTERNAL_API_URL
  ?? process.env.NEXT_PUBLIC_API_URL
  ?? 'http://localhost:8080'

/**
 * 백엔드 API 프록시 Route Handler.
 *
 * 브라우저 → /api/* → 이 핸들러 → 백엔드(localhost:8080) → 응답 + Set-Cookie 전달
 *
 * NextResponse가 아닌 순수 Response를 반환하여 Set-Cookie 헤더가 변조되지 않도록 한다.
 * Node.js fetch의 Headers.forEach()는 set-cookie를 순회하지 않으므로
 * getSetCookie()로 별도 처리한다.
 */
async function handler(
  request: NextRequest,
  { params }: { params: Promise<{ path: string[] }> },
) {
  const { path } = await params
  const backendPath = `/api/${path.join('/')}`
  const url = new URL(backendPath, BACKEND_URL)

  // 쿼리 파라미터 전달
  request.nextUrl.searchParams.forEach((value, key) => {
    url.searchParams.set(key, value)
  })

  // 프록시 요청 헤더 구성 — hop-by-hop 헤더 제외
  const headers = new Headers()
  request.headers.forEach((value, key) => {
    const lower = key.toLowerCase()
    if (lower !== 'host' && lower !== 'connection' && lower !== 'transfer-encoding') {
      headers.set(key, value)
    }
  })
  // NextRequest.headers.forEach()가 cookie를 누락할 수 있으므로 명시적 전달
  const cookieHeader = request.headers.get('cookie')
  if (cookieHeader) {
    headers.set('cookie', cookieHeader)
  }

  // 백엔드 요청
  const backendResponse = await fetch(url.toString(), {
    method: request.method,
    headers,
    body: request.method !== 'GET' && request.method !== 'HEAD'
      ? await request.arrayBuffer()
      : undefined,
    redirect: 'manual',
  })

  // 응답 헤더 구성
  const responseHeaders = new Headers()
  backendResponse.headers.forEach((value, key) => {
    const lower = key.toLowerCase()
    if (lower !== 'transfer-encoding' && lower !== 'connection' && lower !== 'set-cookie') {
      responseHeaders.append(key, value)
    }
  })
  // Set-Cookie는 getSetCookie()로 개별 추출
  for (const cookie of backendResponse.headers.getSetCookie()) {
    responseHeaders.append('set-cookie', cookie)
  }

  // NextResponse 대신 순수 Response 사용 — Next.js의 Set-Cookie 간섭 방지
  return new Response(backendResponse.body, {
    status: backendResponse.status,
    statusText: backendResponse.statusText,
    headers: responseHeaders,
  })
}

export const GET = handler
export const POST = handler
export const PUT = handler
export const PATCH = handler
export const DELETE = handler
