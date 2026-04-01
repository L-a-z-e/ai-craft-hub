# TS-NJ-0003: Middleware Redirect Loop

**Severity:** high | **Frequency:** medium | **Component:** Next.js Middleware

---

## 1. Summary

Next.js middleware에서 리다이렉트를 수행할 때, 리다이렉트 대상 URL이 다시 middleware를 트리거하여
무한 리다이렉트 루프가 발생하는 문제. 브라우저가 `ERR_TOO_MANY_REDIRECTS`를 표시하며 페이지 로딩이 불가능하다.

### Symptoms

- 브라우저에 `ERR_TOO_MANY_REDIRECTS` 또는 `This page isn't working` 표시
- Network 탭에서 301/302 응답이 반복적으로 발생
- 서버 로그에 동일 경로에 대한 요청이 빠르게 반복
- 특정 경로에서만 발생하거나, 로그인 상태에 따라 발생

### Common Causes

- **Redirect target이 middleware scope에 포함**: `/login`으로 리다이렉트하는데 `/login`도 middleware가 처리
- **Matcher config 미설정**: 정적 파일, API route, 공개 경로가 제외되지 않음
- **조건 로직 오류**: 인증 상태 체크 시 redirect 조건이 항상 true
- **Cookie/header 전파 실패**: 리다이렉트 후 인증 정보가 유실되어 다시 리다이렉트

---

## 2. Triage & Severity

### Quick Check

```bash
# 1. 브라우저 Network 탭에서 redirect chain 확인
# Chrome DevTools > Network > Preserve log 체크 후 페이지 접속
# 301/302 응답이 반복되면 redirect loop

# 2. curl로 redirect chain 추적
curl -v -L --max-redirs 5 http://localhost:3000/dashboard 2>&1 | grep -E "< HTTP|< Location"

# Expected output (loop):
# < HTTP/1.1 307 Temporary Redirect
# < Location: /login
# < HTTP/1.1 307 Temporary Redirect
# < Location: /dashboard     <-- 다시 원래 경로로!
```

### Severity Assessment

| Scope | Impact | Action |
|-------|--------|--------|
| 특정 경로 1-2개 | 해당 페이지 접근 불가 | High - 즉시 수정 |
| 로그인/비로그인 전체 | 사이트 전체 접근 불가 | Critical - 긴급 대응 |
| 특정 조건에서만 | 일부 사용자 영향 | Medium - 조건 확인 후 수정 |

---

## 3. Mitigation

### Immediate: 문제 있는 Middleware 비활성화

```typescript
// middleware.ts - 임시로 비활성화
import { NextResponse } from 'next/server'
import type { NextRequest } from 'next/server'

export function middleware(request: NextRequest) {
  return NextResponse.next()  // 모든 요청을 그냥 통과
}
```

### Root Fix: Matcher Config로 공개 경로 제외

```typescript
// middleware.ts
import { NextResponse } from 'next/server'
import type { NextRequest } from 'next/server'

const PUBLIC_PATHS = ['/login', '/register', '/forgot-password', '/api/auth']

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl

  // 공개 경로는 middleware 통과
  if (PUBLIC_PATHS.some(path => pathname.startsWith(path))) {
    return NextResponse.next()
  }

  // 인증 체크
  const token = request.cookies.get('session-token')?.value

  if (!token) {
    const loginUrl = new URL('/login', request.url)
    loginUrl.searchParams.set('callbackUrl', pathname)
    return NextResponse.redirect(loginUrl)
  }

  return NextResponse.next()
}

// matcher config: 정적 파일과 특정 경로 제외
export const config = {
  matcher: [
    /*
     * Match all request paths except:
     * - _next/static (static files)
     * - _next/image (image optimization)
     * - favicon.ico (favicon)
     * - public files (images, etc.)
     * - api routes that don't need auth
     */
    '/((?!_next/static|_next/image|favicon\\.ico|.*\\.(?:svg|png|jpg|jpeg|gif|webp)$|api/public).*)',
  ],
}
```

### Pattern: Auth Middleware with Safe Redirect

```typescript
// middleware.ts - 완전한 예시
import { NextResponse } from 'next/server'
import type { NextRequest } from 'next/server'

const PUBLIC_PATHS = new Set([
  '/login',
  '/register',
  '/forgot-password',
  '/reset-password',
  '/verify-email',
])

const PUBLIC_PATH_PREFIXES = [
  '/api/auth',
  '/api/public',
  '/_next',
  '/static',
]

function isPublicPath(pathname: string): boolean {
  if (PUBLIC_PATHS.has(pathname)) return true
  return PUBLIC_PATH_PREFIXES.some(prefix => pathname.startsWith(prefix))
}

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl

  // 1. Public paths - skip auth check
  if (isPublicPath(pathname)) {
    return NextResponse.next()
  }

  // 2. Check authentication
  const token = request.cookies.get('session-token')?.value

  if (!token) {
    // Redirect to login with callback
    const url = request.nextUrl.clone()
    url.pathname = '/login'
    url.searchParams.set('callbackUrl', pathname)
    return NextResponse.redirect(url)
  }

  // 3. Authenticated user trying to access login page -> redirect to dashboard
  if (token && pathname === '/login') {
    const url = request.nextUrl.clone()
    url.pathname = '/dashboard'
    return NextResponse.redirect(url)
  }

  return NextResponse.next()
}

export const config = {
  matcher: [
    '/((?!_next/static|_next/image|favicon\\.ico|.*\\.(?:svg|png|jpg|jpeg|gif|webp)$).*)',
  ],
}
```

### Common Anti-Patterns

```typescript
// BAD 1: redirect target이 matcher에 포함됨
export function middleware(request: NextRequest) {
  if (!isAuthenticated(request)) {
    return NextResponse.redirect(new URL('/login', request.url))
    // /login도 이 middleware를 통과 → 인증 없음 → /login으로 redirect → loop!
  }
}
export const config = { matcher: ['/:path*'] }  // 모든 경로 매칭

// BAD 2: 잘못된 조건으로 항상 redirect
export function middleware(request: NextRequest) {
  const locale = request.cookies.get('locale')?.value
  if (!locale) {
    // Cookie가 없으면 redirect → redirect 응답에도 cookie 없음 → loop!
    return NextResponse.redirect(new URL('/en' + request.nextUrl.pathname, request.url))
  }
}

// GOOD 2: rewrite 사용 또는 cookie 설정 후 redirect
export function middleware(request: NextRequest) {
  const locale = request.cookies.get('locale')?.value ?? 'en'
  const response = NextResponse.rewrite(
    new URL(`/${locale}${request.nextUrl.pathname}`, request.url)
  )
  if (!request.cookies.get('locale')) {
    response.cookies.set('locale', 'en')
  }
  return response
}
```

---

## 4. Validation

```bash
# 1. curl로 redirect chain 확인 (최대 5회로 제한)
curl -v -L --max-redirs 5 http://localhost:3000/dashboard 2>&1 | grep -E "< HTTP|< Location"

# 정상 결과:
# < HTTP/1.1 307 Temporary Redirect
# < Location: /login?callbackUrl=/dashboard
# < HTTP/1.1 200 OK

# 비정상 결과 (loop):
# < HTTP/1.1 307 Temporary Redirect
# < Location: /login
# < HTTP/1.1 307 Temporary Redirect
# < Location: /login     <-- 동일 경로 반복

# 2. 공개 경로 접근 확인
curl -s -o /dev/null -w "%{http_code}" http://localhost:3000/login
# Expected: 200

# 3. 인증 후 리다이렉트 확인
curl -v -L --max-redirs 3 -b "session-token=valid-token" http://localhost:3000/dashboard 2>&1 | grep -E "< HTTP"
# Expected: < HTTP/1.1 200 OK

# 4. 빌드 & lint
cd apps/web && npm run build && npm run lint
```

---

## 5. Remediation

### Middleware Execution Flow

```
Request
  ↓
[config.matcher check]
  ├─ No match → Skip middleware → Route handler
  └─ Match → Execute middleware()
                ├─ NextResponse.next()     → Continue to route
                ├─ NextResponse.redirect() → 302/307 to new URL
                │                             ↓
                │                     [New request starts from top]
                │                     [config.matcher check again!]  ← loop risk
                └─ NextResponse.rewrite() → Internal rewrite (no new request)
```

### Checklist for Middleware Design

1. **Redirect target을 matcher에서 제외했는가?** (또는 함수 내에서 early return)
2. **정적 파일이 matcher에서 제외되었는가?** (`_next/static`, `_next/image`, `favicon.ico`)
3. **API route 중 public인 것이 제외되었는가?**
4. **Redirect 시 cookie/header가 올바르게 전파되는가?**
5. **조건 로직이 redirect 후에도 동일하게 평가되지 않는가?**

### matcher vs. Function-Level Check

| Approach | Pros | Cons |
|----------|------|------|
| `config.matcher` | 성능 (matching 안 되면 middleware 실행 안 됨) | regex만 가능, 동적 조건 불가 |
| Function 내 early return | 동적 조건 가능 (cookie, header 기반) | 모든 요청에서 middleware 실행 |
| 혼합 (권장) | matcher로 대상 축소 + 함수 내 세밀한 조건 | 두 곳에서 관리 필요 |

### Debug Logging (개발 환경)

```typescript
export function middleware(request: NextRequest) {
  if (process.env.NODE_ENV === 'development') {
    console.log(`[Middleware] ${request.method} ${request.nextUrl.pathname}`)
  }
  // ... rest of middleware
}
```
