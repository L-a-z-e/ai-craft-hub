# TS-NJ-0001: Hydration Mismatch

**Severity:** medium | **Frequency:** high | **Component:** React SSR / Next.js Rendering

---

## 1. Summary

서버에서 렌더링한 HTML과 클라이언트에서 hydration 시 생성한 DOM이 일치하지 않는 문제.
React가 서버/클라이언트 출력의 차이를 감지하면 경고를 발생시키고, 최악의 경우 전체 페이지를 client-side에서 재렌더링한다.

### Symptoms

- `Text content does not match server-rendered HTML`
- `Hydration failed because the initial UI does not match what was rendered on the server`
- `There was an error while hydrating. Because the error happened outside of a Suspense boundary, the entire root will switch to client rendering`
- 페이지 깜빡임 (flash of content)
- SEO에 영향 (서버 HTML과 최종 DOM 불일치)

### Common Causes

- **동적 값**: `Date.now()`, `Math.random()`, `crypto.randomUUID()` 등 서버/클라이언트에서 다른 값 생성
- **Browser API 접근**: `window`, `localStorage`, `navigator` 등 서버에 없는 객체 참조
- **조건부 렌더링**: 서버/클라이언트에서 다른 조건 결과 (`typeof window !== 'undefined'`)
- **잘못된 HTML nesting**: `<p>` 안에 `<div>`, `<a>` 안에 `<a>` 등
- **Third-party script/extension**: 브라우저 확장 프로그램이 DOM을 수정

---

## 2. Triage & Severity

### Error Identification

```
# 브라우저 콘솔에서 확인
# Development mode에서만 상세 에러 표시
# "Expected server HTML to contain a matching <div> in <p>"
# → 잘못된 HTML nesting

# "Text content did not match. Server: "2026-03-31" Client: "2026-04-01"
# → 동적 날짜값
```

### Severity Assessment

| Pattern | Impact | Priority |
|---------|--------|----------|
| HTML nesting error | 구조적 문제, SEO 영향 | High |
| Dynamic value mismatch | 깜빡임, 성능 저하 | Medium |
| Browser extension interference | 개발 환경에서만 발생 | Low |
| Layout shift from mismatch | CLS 점수 악화, UX 저하 | Medium |

---

## 3. Mitigation

### Case 1: Dynamic Values (Date, Random)

```tsx
// BAD: 서버와 클라이언트에서 다른 값 생성
function Greeting() {
  return <p>Current time: {Date.now()}</p>
}

// GOOD: useEffect로 클라이언트에서만 업데이트
'use client'

import { useState, useEffect } from 'react'

function Greeting() {
  const [currentTime, setCurrentTime] = useState<number | null>(null)

  useEffect(() => {
    setCurrentTime(Date.now())
  }, [])

  if (currentTime === null) return <p>Loading...</p>
  return <p>Current time: {currentTime}</p>
}
```

### Case 2: Browser API Access

```tsx
// BAD: 서버에서 window 접근 시도
function ThemeProvider({ children }: { children: React.ReactNode }) {
  const theme = window.matchMedia('(prefers-color-scheme: dark)').matches
    ? 'dark'
    : 'light'
  return <div data-theme={theme}>{children}</div>
}

// GOOD: useEffect + state로 처리
'use client'

import { useState, useEffect } from 'react'

function ThemeProvider({ children }: { children: React.ReactNode }) {
  const [theme, setTheme] = useState('light') // 서버와 동일한 초기값

  useEffect(() => {
    const isDark = window.matchMedia('(prefers-color-scheme: dark)').matches
    setTheme(isDark ? 'dark' : 'light')
  }, [])

  return <div data-theme={theme}>{children}</div>
}
```

### Case 3: Conditional Rendering

```tsx
// BAD: typeof window 체크로 조건부 렌더링
function Navigation() {
  if (typeof window !== 'undefined') {
    return <MobileNav />  // 클라이언트에서만
  }
  return <DesktopNav />    // 서버에서만 → mismatch
}

// GOOD: mounted state 패턴
'use client'

import { useState, useEffect } from 'react'

function Navigation() {
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  if (!mounted) return <DesktopNav />  // 서버와 초기 클라이언트 동일
  return isMobile() ? <MobileNav /> : <DesktopNav />
}
```

### Case 4: Invalid HTML Nesting

```tsx
// BAD: <p> 안에 <div> - HTML spec 위반
<p>
  <div>This is invalid nesting</div>
</p>

// GOOD: 올바른 nesting
<div>
  <div>This is valid nesting</div>
</div>

// BAD: <a> 안에 <a>
<a href="/parent">
  <a href="/child">Nested link</a>  {/* invalid */}
</a>

// GOOD: 구조 변경
<div>
  <a href="/parent">Parent</a>
  <a href="/child">Child</a>
</div>
```

### Case 5: Dynamic Import (SSR disabled)

```tsx
// 특정 컴포넌트를 클라이언트에서만 렌더링
import dynamic from 'next/dynamic'

const MapComponent = dynamic(() => import('@/components/Map'), {
  ssr: false,
  loading: () => <div className="h-96 animate-pulse bg-gray-200" />
})

export default function Page() {
  return <MapComponent />
}
```

---

## 4. Validation

```bash
# 1. Development 모드로 실행하여 콘솔 경고 확인
cd apps/web && npm run dev

# 2. 브라우저 DevTools > Console에서 hydration 경고 확인
# "Warning: Text content did not match" 등

# 3. React DevTools의 Profiler로 불필요한 re-render 확인

# 4. Lighthouse로 CLS(Cumulative Layout Shift) 측정
npx lighthouse http://localhost:3000 --only-categories=performance --output=json | jq '.audits["cumulative-layout-shift"]'
```

```tsx
// suppressHydrationWarning - 의도적 불일치에만 사용 (escape hatch)
<time dateTime={date.toISOString()} suppressHydrationWarning>
  {date.toLocaleDateString()}
</time>
```

> `suppressHydrationWarning`은 경고만 숨길 뿐 실제 mismatch를 해결하지 않는다. `<time>`, `<span>` 등 텍스트 노드에 한정하여 사용하고, 구조적 mismatch에는 사용하지 않는다.

---

## 5. Remediation

### Prevention Patterns

```tsx
// 1. Custom hook: useIsClient
'use client'

import { useState, useEffect } from 'react'

export function useIsClient() {
  const [isClient, setIsClient] = useState(false)
  useEffect(() => setIsClient(true), [])
  return isClient
}

// Usage
function MyComponent() {
  const isClient = useIsClient()
  return isClient ? <ClientOnlyContent /> : <Skeleton />
}

// 2. Custom hook: useLocalStorage (hydration-safe)
'use client'

import { useState, useEffect } from 'react'

export function useLocalStorage<T>(key: string, initialValue: T) {
  const [value, setValue] = useState<T>(initialValue) // server-safe initial

  useEffect(() => {
    const stored = localStorage.getItem(key)
    if (stored) setValue(JSON.parse(stored))
  }, [key])

  const setAndStore = (newValue: T) => {
    setValue(newValue)
    localStorage.setItem(key, JSON.stringify(newValue))
  }

  return [value, setAndStore] as const
}
```

### Debugging Checklist

1. 에러 메시지에서 불일치하는 요소 확인
2. 해당 컴포넌트가 Server Component인지 Client Component인지 확인
3. `Date`, `Math.random`, `window`, `localStorage` 등 동적 값 사용 여부 확인
4. HTML nesting이 올바른지 확인 (W3C validator)
5. Third-party 라이브러리가 직접 DOM을 조작하는지 확인
6. 브라우저 확장 프로그램을 비활성화하고 테스트

### Server/Client Rendering Model

```
Server (Node.js)                    Client (Browser)
    |                                    |
    | -- renderToString() -->            |
    |    HTML string generated           |
    |                                    |
    |    ---- HTML sent to browser ----> |
    |                                    |
    |                                    | -- hydrateRoot()
    |                                    |    DOM tree compared
    |                                    |    Event handlers attached
    |                                    |
    |                                    | mismatch? → console warning
    |                                    |              + potential re-render
```
