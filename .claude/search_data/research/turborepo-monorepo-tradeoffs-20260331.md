# 리서치 보고서: Turborepo 모노레포 실전 사례 + 트레이드오프

## TL;DR

- Turborepo는 **설정 15분, turbo.json 20줄**로 시작할 수 있는 가장 진입장벽 낮은 모노레포 도구이며, 10-패키지 규모에서 Nx 대비 **cold build 3배, cached build 4배 빠름**
- 그러나 **모듈 경계 강제, 코드 생성기, 의존성 그래프 시각화, 분산 CI**가 없어 패키지 50+ 규모에서는 Nx가 우위
- **pnpm + Turborepo + Next.js + Expo** 조합은 타입/로직 공유에 효과적이나, Metro bundler의 symlink 호환성, EAS Build의 pnpm 미지원 등 실전 함정이 존재
- ai-craft-hub(Next.js 16 + Expo SDK 55 + Spring Boot 4, 1-3명 팀)에는 Turborepo가 적합 — 단, UI 컴포넌트 공유는 제한적이며 순수 타입/로직 공유에 집중해야 함

---

## 1. Turborepo 실제 기업 적용 사례

### LINE+ UVP 프로젝트
- **규모**: 비디오 플레이어 코어 + UI 래퍼 + 데모 앱 + 공유 설정 패키지
- **도입 이유**: 복잡한 빌드 스크립트 의존성 관리, 반복 빌드 제거
- **성과**: 13개 태스크 재실행 시 캐시 히트로 **7분 -> 0.64초 (약 650배 개선)**
- **핵심 가치**: `--graph`, `--profile` 플래그로 빌드 병목 시각화
- 출처: [LINE Engineering - Turborepo로 모노레포 개발 경험 향상하기](https://engineering.linecorp.com/ko/blog/monorepo-with-turborepo/)

### SOCAR 프론트엔드
- **규모**: 29명 프론트엔드 개발자, ~66개 레포지토리
- **도입 이유**: 코드 중복, 라이브러리 관리 문제 해결
- **Turborepo 선택 근거**: "빠른 빌드 속도, 병렬 실행, 원격 캐싱" + Lerna/Nx 대비 최소 설정
- **성과**: `turbo/gen` + Plop 조합으로 새 프로젝트 생성/설정 시간 **80% 이상 감소**
- 출처: [SOCAR Tech Blog - 프론트엔드 모노레포](https://tech.socarcorp.kr/fe/2024/08/29/web-monorepo-chapter-1.html)

### 원더월 프론트엔드
- **규모**: 4개 프로젝트 (React.js, Next.js, Qwik, Astro)
- **도입 이유**: 동일 디자인 베이스인데 컴포넌트를 4번씩 중복 작성
- **Turborepo 선택 근거**: Vercel 배포 사용 중 + 최소 설정
- **겪은 문제**: 커밋/PR이 어떤 프로젝트인지 구분 어려움 -> prefix 컨벤션으로 해결
- **현실적 판단**: 메인 웹 플랫폼은 모노레포에 넣지 않음 (도메인/컴포넌트/배포가 다르기 때문)
- 출처: [원더월 Tech - 모노레포 적용기](https://tech.wonderwall.kr/articles/monorepo/)

### 토스 (Toss)
- **규모**: 200여개 서비스, 기여자 50-60명, 일 평균 60+ PR 머지, 저장소 40GB+
- **사용 도구**: Yarn Berry (PnP) + CircleCI Dynamic Configuration (Turborepo가 아닌 자체 최적화)
- **최적화 성과**:
  - 병렬화: 45분 -> 6분 (5배 단축)
  - Docker Base Image: checkout 36분 -> 22초
  - Standalone 빌드: Docker 이미지 4GB -> 200MB (20배 축소)
- **시사점**: 200+ 서비스 규모에서는 Turborepo 단독이 아닌 CI/CD 레벨의 커스텀 최적화가 필수
- 출처: [토스 테크 - 200여개 서비스 모노레포의 파이프라인 최적화](https://toss.tech/article/monorepo-pipeline)

### cal.com
- **규모**: 100+ 패키지
- **마이그레이션**: Lerna -> Turborepo
- **성과**: 전체 빌드 12분 -> remote cache 히트 시 2분 이내
- **pain point**: 패키지 100개 넘어가면서 pipeline 설정 복잡화

---

## 2. Turborepo vs Nx: 실전 비교

### 벤치마크 수치 (10-패키지 모노레포 기준)

| 항목 | Turborepo | Nx | 배수 |
|------|-----------|-----|------|
| Cold Build | 2.8s | 8.3s | 3x |
| Cached Build | 0.3s | 1.2s | 4x |
| Incremental Build | 0.8s | 2.1s | 2.6x |
| First Build (대규모) | 2m 47s | 2m 31s | Nx 약간 빠름 |
| Cached Build (대규모) | 387ms | 421ms | 거의 동일 |

출처: [DEV Community - Why I Chose Turborepo Over Nx](https://dev.to/saswatapal/why-i-chose-turborepo-over-nx-monorepo-performance-without-the-complexity-1afp), [Medium - I Migrated a Monorepo Twice to Compare](https://navanathjadhav.medium.com/turborepo-vs-nx-i-migrated-a-monorepo-twice-to-compare-38e95e434273)

### 설정 복잡도 비교

| 항목 | Turborepo | Nx |
|------|-----------|-----|
| 설정 시간 | 15분 | 4시간 (자동 마이그레이션 도구 포함 2.5시간) |
| 설정 파일 크기 | turbo.json 20줄 | nx.json + project.json 200줄+ |
| 마이그레이션 | 거의 zero-config | 수동 수정 필요 (경로 참조, 빌드 스크립트) |

### Turborepo에 없고 Nx에 있는 것

| 기능 | Turborepo | Nx |
|------|-----------|-----|
| 의존성 그래프 시각화 | `turbo ls`, `turbo query` (기본적) | `nx graph` (인터랙티브 웹 UI) |
| 모듈 경계 강제 | 없음 (아무 패키지나 import 가능) | `@nx/enforce-module-boundaries` lint 규칙 |
| 코드 생성기 | 없음 (별도 도구 필요) | `nx generate` 내장 |
| 분산 CI (DTE) | 없음 (단일 머신 내 병렬화만) | Nx Cloud DTE (머신 간 태스크 분배) |
| Task Sandboxing | 없음 (빌드 중 파일시스템 어디든 읽기/쓰기 가능) | 선언된 inputs/outputs 외 접근 감지/경고 |
| AI 통합 | 없음 | MCP 서버로 모노레포 컨텍스트 제공 (2026~) |

출처: [DEV Community - Nx vs Turborepo: Integrated Ecosystem or High-Speed Task Runner?](https://dev.to/thedavestack/nx-vs-turborepo-integrated-ecosystem-or-high-speed-task-runner-the-key-decision-for-your-monorepo-279), [PkgPulse - Turborepo vs Nx 2026](https://www.pkgpulse.com/blog/turborepo-vs-nx-monorepo-2026)

### 실제 이탈 사례

**Turborepo -> Nx 전환 이유:**
- 순환 의존성을 Turborepo가 잡지 못하고 "캐시된 깨진 상태를 그대로 스테이징에 배포"한 사례
- 팀/패키지 수 증가 시 아키텍처 경계 강제 필요
- `nx affected` 명령으로 PR당 빌드 대상 12개 -> 3-4개로 감소

**Nx -> Turborepo 전환 이유:**
- Nx의 "추상화 레이어가 저장소를 제어에서 벗어나게 한다"는 피드백
- 설정 복잡도로 인한 오버헤드

출처: [Nx 공식 - Migrating from Turborepo](https://nx.dev/docs/guides/adopting-nx/from-turborepo), [Turborepo 공식 - Migrating from Nx](https://turborepo.dev/docs/guides/migrating-from-nx)

### 의사결정 프레임워크

| 선택 기준 | Turborepo | Nx |
|-----------|-----------|-----|
| 팀 규모 | 1-15명 | 15명+ |
| 패키지 수 | 5-50개 | 50개+ |
| 핵심 니즈 | 빌드 속도 + 최소 설정 | 구조적 거버넌스 + 코드 생성 |
| 팀 성숙도 | 자율적 아키텍처 관리 가능 | 다양한 수준의 개발자 일관성 필요 |
| 철학 | 전술적 (즉각적 성과) | 전략적 (지속가능한 구조) |

출처: [PkgPulse - Turborepo vs Nx 2026](https://www.pkgpulse.com/blog/turborepo-vs-nx-monorepo-2026)

---

## 3. pnpm + Turborepo + Next.js + Expo: 타입 공유의 현실

### 잘 되는 것

- **순수 TypeScript 타입/스키마 공유**: `packages/shared/`에 Zod 스키마, TS interface 정의 -> web/mobile 모두 import 가능
- **tRPC를 통한 end-to-end type safety**: create-t3-turbo 패턴으로 검증됨
- **TypeScript source 직접 export**: 컴파일된 JS 대신 raw TS를 export하면 각 앱이 자체 런타임에 맞게 트랜스파일 (권장 패턴)
- **`workspace:*` 프로토콜**: pnpm의 workspace protocol로 항상 로컬 버전 사용 보장

출처: [Expo 공식 문서 - Work with monorepos](https://docs.expo.dev/guides/monorepos/), [GitHub - t3-oss/create-t3-turbo](https://github.com/t3-oss/create-t3-turbo)

### 실전 함정과 해결

#### 함정 1: Metro bundler의 pnpm symlink 미호환

**문제**: Metro가 pnpm의 symlink를 따라가지 못해 workspace 패키지 import 실패
**해결**: `.npmrc`에 `node-linker=hoisted` 설정으로 flat node_modules 생성
**트레이드오프**: pnpm의 strict 의존성 격리 장점을 포기해야 함

출처: [Medium - How I Finally Got a React Native Monorepo Working](https://medium.com/code-sense/how-i-finally-got-a-react-native-monorepo-working-with-turbo-pnpm-and-an-expo-shell-after-c8afd85522ea)

#### 함정 2: EAS Build의 pnpm 미지원

**문제**: "Expo의 EAS build 시스템은 내부적으로 Yarn을 가정" -- pnpm workspace 레이아웃을 제대로 해석 못함
**해결**: 개발은 pnpm workspace, 프로덕션은 내부 패키지를 npm registry에 publish하는 이중 전략
**트레이드오프**: 개발/프로덕션 의존성 해결 방식의 불일치

출처: [Medium - How I Finally Got a React Native Monorepo Working](https://medium.com/code-sense/how-i-finally-got-a-react-native-monorepo-working-with-turbo-pnpm-and-an-expo-shell-after-c8afd85522ea)

#### 함정 3: React 버전 불일치

**문제**: 마이너/패치 버전이라도 React/React Native 버전이 다르면 red screen과 Metro 실패 발생
**해결**: hoisting 환경에서 모든 앱이 동일한 React 버전 사용하도록 강제
**현실**: create-t3-turbo도 "React 19를 모든 곳에서 사용하기 위해 Expo 53 canary로 이동"

출처: [GitHub - create-t3-turbo Issues #1274](https://github.com/t3-oss/create-t3-turbo/discussions/1274), [GitHub - create-t3-turbo Issues #953](https://github.com/t3-oss/create-t3-turbo/issues/953)

#### 함정 4: UI 컴포넌트 공유의 한계

**현실**: React Native (`<View>`)와 React DOM (`<div>`)의 기본 요소가 다름
**시도**: react-native-web, Tamagui, Gluestack, NativeWind -- 각각 추가 복잡도 발생
**권장**: UI 컴포넌트 공유는 제한적으로만. **타입, 비즈니스 로직, 유틸리티, 검증 스키마** 공유에 집중

#### 함정 5: RSC (React Server Components)와 Expo

**현실**: Next.js 16의 RSC는 서버에서만 실행 -> Expo에서 재사용 불가
**공유 가능 범위**: Client Components + 순수 로직만

---

## 4. Turborepo의 명확한 한계점

### 안정성 문제

- **빌드 실패 시 무한 대기**: "빌드가 실패해도 프로세스가 종료되지 않고 무한 대기, CI 파이프라인을 수동으로 중단해야 했음" (대규모 레포에서 랜덤 발생)
- **CPU 100% 점유**: 개발 모드에서 변경 없어도 CPU가 풀로 돌며 기계 과열 (초기 버전에서 보고, 2.x에서 개선)
- **TUI 사용성**: 대규모 모노레포에서 수백 개 태스크 중 실행 중인 것 찾기 어려움, 스크롤이 인위적으로 느림

출처: [Tolgee - Is Turborepo overhyped?](https://tolgee.io/blog/turborepo-overhyped), [GitHub - vercel/turborepo Issues #1186](https://github.com/vercel/turborepo/issues/1186), [GitHub - vercel/turborepo Discussions #10491](https://github.com/vercel/turborepo/discussions/10491)

### 캐싱 함정

- **outputs 미정의 시 캐시 무효**: outputs를 정확히 선언하지 않으면 매번 전체 빌드 실행
- **환경변수 필터링**: 기본적으로 `env`/`globalEnv`에 선언된 변수만 전달 -> CI에서 변수 누락 발생
- **캐시 디버깅 어려움**: 왜 캐시가 히트/미스했는지 파악이 직관적이지 않음 (`--dry-run`으로 확인 가능하지만 번거로움)
- **false cache hit 가능**: task sandboxing 없이 빌드 중 파일시스템 어디든 접근 가능 -> 선언되지 않은 파일 의존성으로 인한 잘못된 캐시 히트

출처: [DEV Community - Pitfalls When Adding Turborepo](https://dev.to/_gdelgado/pitfalls-when-adding-turborepo-to-your-project-4cel)

### 아키텍처 제약

- **순환 의존성 미감지**: "개발자가 실수로 두 패키지 사이에 순환 의존성을 만들었는데, Turborepo가 잡지 못하고 깨진 상태를 캐시해서 스테이징까지 배포됨"
- **Vercel 종속**: Remote Cache가 Vercel에 최적화 -- 셀프호스트는 커뮤니티 솔루션 의존
- **비-Next.js 프레임워크**: Express 등 비-Next.js 프레임워크에서는 "아직 파고들어야 할 부분이 있음"

출처: [DEV Community - Nx vs Turborepo](https://dev.to/thedavestack/nx-vs-turborepo-integrated-ecosystem-or-high-speed-task-runner-the-key-decision-for-your-monorepo-279)

---

## 5. 소규모 팀(1-3명)에서의 판단

### 팀 규모별 권장 도구 (2026 기준)

| 규모 | 권장 도구 | 근거 |
|------|----------|------|
| 1-3명 | npm/pnpm workspace + Makefile | 도구 오버헤드 최소화, 빌드 시간이 아직 문제 아님 |
| 3-15명 | **Turborepo** | 설정 15분, 캐싱 이점 체감 시작 |
| 15-50명 | Turborepo + Nx Cloud 또는 Nx | 아키텍처 경계 강제 필요 |
| 50명+ | Nx (풀 세트) | 분산 CI, 코드 생성, 거버넌스 필수 |

출처: [PkgPulse - Turborepo vs Nx 2026](https://www.pkgpulse.com/blog/turborepo-vs-nx-monorepo-2026)

### 모노레포가 오버엔지니어링인 경우

- 단일 앱만 운영 (공유할 코드 없음)
- 아직 공유 라이브러리 필요성이 없는 초기 단계
- CI/CD 파이프라인이 아예 없는 단계
- "모노레포를 위한 모노레포" (도구 경험 자체가 목적)

출처: [TheCodeBeast - Should Your Startup Use TurboRepo in 2025?](https://thecodebeast.com/monorepo-madness-should-your-startup-embrace-turborepo-in-2025/)

### 모노레포가 정당화되는 소규모 팀 조건

- **여러 배포 단위 존재** (웹 + 모바일 + API)
- **공유 타입/로직 필요** (멀티레포에서 npm publish -> install 사이클이 DX 저하)
- **일관된 설정 유지** (ESLint, TypeScript, Prettier 등)
- 한 개발자도 "1-2시간이면 기존 프로젝트를 Turborepo 모노레포로 전환 가능"

출처: [DEV Community - My Experience with TurboRepo & Monorepos](https://dev.to/divyanshulohani/my-experience-with-turborepo-monorepos-from-chaos-to-sanity-1h0f)

---

## 6. ai-craft-hub에 대한 시사점

### 현재 상태 분석

```
apps/web/          Next.js 16 (App Router)
apps/mobile/       Expo SDK 55
packages/shared/   공유 타입, API 클라이언트
packages/ui/       공유 UI 컴포넌트 (NativeWind)
server/            Spring Boot 4 + Kotlin (Hexagonal)
```

- pnpm 10.33.0 + Turborepo 2.5.0 이미 설정됨
- 1-3명 소규모 팀

### 판단

**Turborepo 유지가 적절한 이유:**
1. 이미 설정됨 (전환 비용 = 0)
2. 3개 배포 단위 (web + mobile + server) -> 타입/로직 공유 실익 있음
3. 소규모 팀에서 Nx의 추가 복잡도는 불필요
4. Vercel 배포 시 Remote Cache 무료

**주의할 점:**
1. `packages/ui/`의 UI 컴포넌트 공유는 현실적 한계 인지 (React DOM vs React Native)
2. Metro + pnpm symlink 문제 -> `.npmrc`에 `node-linker=hoisted` 필요할 수 있음
3. EAS Build 시 pnpm 호환성 확인 필요
4. `turbo.json`의 outputs 정확히 선언 (캐시 무효화 방지)
5. React 버전을 모든 앱에서 통일

### 권장 아키텍처

```
packages/
  shared/     -> 순수 TS: 타입, Zod 스키마, 상수, 유틸 (완전 공유 가능)
  ui/         -> 플랫폼별 분리 또는 NativeWind 기반 공통 (제한적 공유)
                 현실적으로는 web-ui/ + mobile-ui/ 분리가 안전
```

---

## 커뮤니티 의견 종합

- "Turborepo는 '시작하기 쉬운 도구'이지 '스케일링 도구'가 아님" -- 다수 동의
- "솔로 개발자나 소규모 팀에서도 멀티패키지 앱이면 Turborepo는 의미 있음" -- 다수 동의
- "Nx config 200줄 vs Turborepo 20줄" -- Turborepo 지지자의 핵심 논거
- "순환 의존성을 잡지 못해 스테이징에 깨진 빌드가 올라간 적 있음" -- Turborepo 비판의 핵심
- "50+ 패키지 넘어가면 Nx의 프로젝트 그래프와 경계 강제가 필수" -- 중립적 합의

---

## 한계 및 불확실한 부분

1. **Nx의 Rust 마이그레이션 완료 후 성능 격차**: Nx가 2025년 Rust 코어 전환을 진행 중이며, 완료 후 Turborepo와의 성능 차이가 줄어들 수 있음
2. **Expo SDK 55와 pnpm의 호환성**: 최신 SDK에서의 실전 보고가 아직 제한적
3. **Next.js 16의 RSC와 모노레포 타입 공유**: Next.js 16 특유의 변경사항에 대한 실전 사례 부족
4. **Turborepo Remote Cache 셀프호스트**: 공식 지원 수준과 안정성에 대한 정보 제한적

---

## 출처

| # | 제목 | URL | 유형 | 날짜 |
|---|------|-----|------|------|
| 1 | LINE Engineering - Turborepo로 모노레포 개발 경험 향상하기 | [링크](https://engineering.linecorp.com/ko/blog/monorepo-with-turborepo/) | 기업 블로그 | 2023 |
| 2 | SOCAR Tech Blog - 프론트엔드 모노레포 | [링크](https://tech.socarcorp.kr/fe/2024/08/29/web-monorepo-chapter-1.html) | 기업 블로그 | 2024-08 |
| 3 | 원더월 Tech - 모노레포 적용기 | [링크](https://tech.wonderwall.kr/articles/monorepo/) | 기업 블로그 | 2024 |
| 4 | 토스 - 200여개 서비스 모노레포의 파이프라인 최적화 | [링크](https://toss.tech/article/monorepo-pipeline) | 기업 블로그 | 2024 |
| 5 | Tolgee - Is Turborepo overhyped? | [링크](https://tolgee.io/blog/turborepo-overhyped) | 기술 블로그 | 2024 |
| 6 | DEV - Why I Chose Turborepo Over Nx | [링크](https://dev.to/saswatapal/why-i-chose-turborepo-over-nx-monorepo-performance-without-the-complexity-1afp) | 개인 블로그 | 2025 |
| 7 | DEV - Nx vs Turborepo: Integrated Ecosystem or High-Speed Task Runner? | [링크](https://dev.to/thedavestack/nx-vs-turborepo-integrated-ecosystem-or-high-speed-task-runner-the-key-decision-for-your-monorepo-279) | 개인 블로그 | 2025 |
| 8 | Medium - Turborepo vs Nx: I Migrated a Monorepo Twice to Compare | [링크](https://navanathjadhav.medium.com/turborepo-vs-nx-i-migrated-a-monorepo-twice-to-compare-38e95e434273) | 개인 블로그 | 2026-03 |
| 9 | PkgPulse - Turborepo vs Nx 2026 | [링크](https://www.pkgpulse.com/blog/turborepo-vs-nx-monorepo-2026) | 기술 블로그 | 2026 |
| 10 | DEV - Turborepo, Nx, and Lerna: The Truth about Monorepo Tooling in 2026 | [링크](https://dev.to/dataformathub/turborepo-nx-and-lerna-the-truth-about-monorepo-tooling-in-2026-71) | 기술 블로그 | 2026 |
| 11 | DEV - Pitfalls When Adding Turborepo | [링크](https://dev.to/_gdelgado/pitfalls-when-adding-turborepo-to-your-project-4cel) | 개인 블로그 | 2024 |
| 12 | Medium - How I Finally Got a React Native Monorepo Working with Turbo, PNPM, and Expo | [링크](https://medium.com/code-sense/how-i-finally-got-a-react-native-monorepo-working-with-turbo-pnpm-and-an-expo-shell-after-c8afd85522ea) | 개인 블로그 | 2025 |
| 13 | GitHub - t3-oss/create-t3-turbo | [링크](https://github.com/t3-oss/create-t3-turbo) | GitHub | - |
| 14 | Expo 공식 - Work with monorepos | [링크](https://docs.expo.dev/guides/monorepos/) | 공식 문서 | - |
| 15 | Nx 공식 - Migrating from Turborepo | [링크](https://nx.dev/docs/guides/adopting-nx/from-turborepo) | 공식 문서 | - |
| 16 | TheCodeBeast - Should Your Startup Use TurboRepo in 2025? | [링크](https://thecodebeast.com/monorepo-madness-should-your-startup-embrace-turborepo-in-2025/) | 기술 블로그 | 2025 |
| 17 | DEV - My Experience with TurboRepo & Monorepos | [링크](https://dev.to/divyanshulohani/my-experience-with-turborepo-monorepos-from-chaos-to-sanity-1h0f) | 개인 블로그 | 2025 |
| 18 | GitHub - vercel/turborepo Issues #1186 | [링크](https://github.com/vercel/turborepo/issues/1186) | GitHub Issue | 2022 |
| 19 | GitHub - vercel/turborepo Discussions #10491 | [링크](https://github.com/vercel/turborepo/discussions/10491) | GitHub Discussion | 2025 |
| 20 | Nx 공식 - Nx vs Turborepo | [링크](https://nx.dev/docs/guides/adopting-nx/nx-vs-turborepo) | 공식 문서 | - |
