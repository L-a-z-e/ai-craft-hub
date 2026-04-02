import { NextResponse, type NextRequest } from 'next/server'

const PROTECTED_PATHS = ['/profile', '/harnesses', '/dashboard', '/settings']
const AUTH_PATHS = ['/login', '/register']

export function proxy(request: NextRequest) {
  const { pathname } = request.nextUrl
  const hasAccessToken = request.cookies.has('access_token')

  // 인증 필요한 경로에 토큰 없으면 → 로그인으로
  if (PROTECTED_PATHS.some((path) => pathname.startsWith(path)) && !hasAccessToken) {
    const loginUrl = new URL('/login', request.url)
    loginUrl.searchParams.set('redirect', pathname)
    return NextResponse.redirect(loginUrl)
  }

  // 이미 인증된 상태에서 로그인/회원가입 접근 → 프로필로
  if (AUTH_PATHS.some((path) => pathname.startsWith(path)) && hasAccessToken) {
    return NextResponse.redirect(new URL('/profile', request.url))
  }

  return NextResponse.next()
}

export const config = {
  matcher: [
    '/profile/:path*',
    '/harnesses/:path*',
    '/dashboard/:path*',
    '/settings/:path*',
    '/login',
    '/register',
  ],
}
