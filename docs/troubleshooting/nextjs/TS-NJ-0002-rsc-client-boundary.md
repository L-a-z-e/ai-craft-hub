# TS-NJ-0002: RSC/Client Boundary Error

**Severity:** medium | **Frequency:** high | **Component:** React Server Components / Next.js App Router

---

## 1. Summary

React Server Component(RSC)에서 클라이언트 전용 기능(hooks, event handlers, browser APIs)을 사용하거나,
Server/Client Component 경계에서 데이터 전달 규칙을 위반하는 문제.
App Router에서 가장 자주 마주치는 에러 유형 중 하나다.

### Symptoms

- `You're importing a component that needs useState. It only works in a Client Component but none of its parents are marked with "use client"`
- `useEffect only works in Client Components. Add the "use client" directive at the top of the file to use it`
- `Event handlers cannot be passed to Client Component props`
- `Functions cannot be passed directly to Client Components unless you explicitly expose it by marking it with "use server"`
- 빌드 실패 또는 런타임 에러

### Common Causes

- **`use client` 누락**: hooks/event handlers를 사용하는 컴포넌트에 directive 미선언
- **Non-serializable props**: Server Component에서 Client Component로 함수/클래스 인스턴스 전달
- **경계 설계 실수**: Client Component가 너무 넓거나, Server Component 안에 불필요한 client 코드 배치
- **Third-party 라이브러리**: `use client`가 없는 라이브러리를 Server Component에서 사용

---

## 2. Triage & Severity

### Error Type Classification

| Error Message | Root Cause | Fix Approach |
|--------------|-----------|--------------|
| `useState/useEffect only works in Client Components` | `use client` 누락 | directive 추가 또는 컴포넌트 분리 |
| `Functions cannot be passed directly` | 비직렬화 가능한 props | props 재설계, Server Actions 사용 |
| `Unsupported Server Component type` | 잘못된 export | default export 확인 |
| `async/await is not yet supported in Client Components` | Client Component에서 async | Server Component로 이동 또는 useEffect |

### Quick Diagnosis

```bash
# 에러가 발생하는 파일에서 use client 확인
head -5 apps/web/src/components/SomeComponent.tsx
# 첫 줄에 'use client'가 있는지 확인

# hooks 사용 여부 검색
grep -n "useState\|useEffect\|useRef\|useContext\|useReducer" apps/web/src/components/SomeComponent.tsx
```

---

## 3. Mitigation

### Case 1: `use client` Directive 추가

```tsx
// BAD: hooks를 사용하지만 'use client' 없음
import { useState } from 'react'

export default function Counter() {
  const [count, setCount] = useState(0)  // Error!
  return <button onClick={() => setCount(count + 1)}>{count}</button>
}

// GOOD: 파일 최상단에 'use client' 선언
'use client'

import { useState } from 'react'

export default function Counter() {
  const [count, setCount] = useState(0)
  return <button onClick={() => setCount(count + 1)}>{count}</button>
}
```

### Case 2: Server/Client Component 분리 (Composition Pattern)

```tsx
// BAD: 전체 페이지를 Client Component로 만듦 (RSC 이점 상실)
'use client'

export default function ProductPage({ params }: { params: { id: string } }) {
  const [quantity, setQuantity] = useState(1)
  const product = await fetchProduct(params.id)  // Error: async in client
  return (
    <div>
      <h1>{product.name}</h1>
      <p>{product.description}</p>
      <QuantitySelector value={quantity} onChange={setQuantity} />
    </div>
  )
}

// GOOD: Server Component(page)에서 데이터 fetch, Client Component는 인터랙션만
// app/products/[id]/page.tsx (Server Component - no 'use client')
import { QuantitySelector } from '@/components/QuantitySelector'

export default async function ProductPage({ params }: { params: { id: string } }) {
  const product = await fetchProduct(params.id)  // Server에서 fetch
  return (
    <div>
      <h1>{product.name}</h1>
      <p>{product.description}</p>
      <QuantitySelector productId={product.id} price={product.price} />
    </div>
  )
}

// components/QuantitySelector.tsx
'use client'

import { useState } from 'react'

export function QuantitySelector({ productId, price }: { productId: string; price: number }) {
  const [quantity, setQuantity] = useState(1)
  return (
    <div>
      <button onClick={() => setQuantity(q => Math.max(1, q - 1))}>-</button>
      <span>{quantity}</span>
      <button onClick={() => setQuantity(q => q + 1)}>+</button>
      <p>Total: ${(price * quantity).toFixed(2)}</p>
    </div>
  )
}
```

### Case 3: Children Pattern (Server Component inside Client Component)

```tsx
// Client Component가 Server Component를 children으로 받음
// components/Sidebar.tsx
'use client'

import { useState } from 'react'

export function Sidebar({ children }: { children: React.ReactNode }) {
  const [isOpen, setIsOpen] = useState(false)
  return (
    <aside className={isOpen ? 'w-64' : 'w-16'}>
      <button onClick={() => setIsOpen(!isOpen)}>Toggle</button>
      {isOpen && children}  {/* children은 Server Component 가능 */}
    </aside>
  )
}

// app/layout.tsx (Server Component)
import { Sidebar } from '@/components/Sidebar'
import { NavigationLinks } from '@/components/NavigationLinks'  // Server Component

export default function Layout({ children }: { children: React.ReactNode }) {
  return (
    <div className="flex">
      <Sidebar>
        <NavigationLinks />  {/* Server Component를 children으로 전달 */}
      </Sidebar>
      <main>{children}</main>
    </div>
  )
}
```

### Case 4: Non-Serializable Props 해결

```tsx
// BAD: 함수를 Server -> Client로 전달
// app/page.tsx (Server Component)
export default function Page() {
  const handleClick = () => console.log('clicked')
  return <ClientButton onClick={handleClick} />  // Error!
}

// GOOD Option 1: Server Actions 사용
// app/actions.ts
'use server'

export async function handleSubmit(formData: FormData) {
  const name = formData.get('name')
  await saveToDatabase(name)
}

// app/page.tsx (Server Component)
import { handleSubmit } from './actions'
import { SubmitButton } from '@/components/SubmitButton'

export default function Page() {
  return (
    <form action={handleSubmit}>
      <input name="name" />
      <SubmitButton />
    </form>
  )
}

// GOOD Option 2: Client Component 내에서 함수 정의
'use client'

export function ClientButton() {
  const handleClick = () => console.log('clicked')
  return <button onClick={handleClick}>Click me</button>
}
```

### Case 5: Third-Party Library Wrapper

```tsx
// BAD: Server Component에서 client-only 라이브러리 직접 사용
import { Chart } from 'chart.js'  // browser API 필요

export default function Dashboard() {
  return <Chart data={data} />  // Error!
}

// GOOD: wrapper Client Component 생성
// components/ChartWrapper.tsx
'use client'

import { Chart } from 'chart.js'

export function ChartWrapper({ data }: { data: ChartData }) {
  return <Chart data={data} />
}

// app/dashboard/page.tsx (Server Component)
import { ChartWrapper } from '@/components/ChartWrapper'

export default async function Dashboard() {
  const data = await fetchChartData()  // Server에서 fetch
  return <ChartWrapper data={data} />  // serializable data만 전달
}
```

---

## 4. Validation

```bash
# 1. 빌드로 Server/Client boundary 에러 확인
cd apps/web && npm run build

# 2. 개발 서버에서 런타임 에러 확인
cd apps/web && npm run dev
# 브라우저 콘솔에서 RSC 관련 에러 없는지 확인

# 3. lint로 잠재적 문제 감지
cd apps/web && npm run lint
```

### Boundary Check Checklist

- [ ] `use client` 파일에서 `async function` 컴포넌트를 사용하지 않는가
- [ ] Server Component에서 hooks(`useState`, `useEffect` 등)를 사용하지 않는가
- [ ] Server -> Client로 전달하는 props가 모두 serializable인가 (string, number, boolean, array, plain object)
- [ ] Client Component에서 Server Component를 import하여 직접 렌더링하지 않는가 (children pattern 사용)

---

## 5. Remediation

### Component Type Decision Tree

```
컴포넌트가 필요로 하는 것은?

├─ Data fetching (async/await) → Server Component
├─ DB/파일시스템 직접 접근 → Server Component
├─ Sensitive data (API keys) → Server Component
│
├─ useState / useEffect → Client Component
├─ Event handlers (onClick, onChange) → Client Component
├─ Browser APIs (window, localStorage) → Client Component
├─ Third-party hooks 라이브러리 → Client Component
│
└─ Static UI (no interactivity) → Server Component (default)
```

### Serializable Props Reference

| Type | Serializable | Notes |
|------|-------------|-------|
| `string`, `number`, `boolean`, `null` | Yes | primitive types |
| `Array`, plain `Object` | Yes | nested values도 serializable이어야 함 |
| `Date` | No | `.toISOString()` 후 전달 |
| `Function` | No | Server Actions 또는 Client 내 정의 |
| `Class instance` | No | plain object로 변환 후 전달 |
| `Map`, `Set` | No | Array/Object로 변환 |
| `React element` (`<Component />`) | Yes | children으로 전달 가능 |

### File Organization Convention

```
app/
  page.tsx                    # Server Component (default)
  layout.tsx                  # Server Component (default)

components/
  server/                     # Server Components
    ProductDetails.tsx
    RecommendationList.tsx
  client/                     # Client Components (all have 'use client')
    SearchInput.tsx
    CartButton.tsx
    ThemeToggle.tsx
  ui/                         # Shared UI (can be either, usually client)
    Button.tsx                # 'use client'
    Modal.tsx                 # 'use client'
```
