# 페이지네이션 방식 선택

## 언제 이 판단이 필요한가
- 목록 조회 API 설계 시
- 기존 Offset 페이지네이션이 뒤 페이지에서 느려질 때
- 실시간 데이터 추가/삭제로 페이지 경계가 어긋날 때

## 판단 기준 (순서대로 체크)

```
목록 조회에 페이지네이션이 필요한가?
│
├─ 1. 데이터 규모는?
│  ├─ 소규모 (수만 건 이하) → Offset으로 충분
│  └─ 대규모 (수십만 건+) → 2번으로
│
├─ 2. 랜덤 페이지 접근이 필요한가? ("3페이지로 바로 이동")
│  ├─ YES (관리자/백오피스)
│  │  ├─ 데이터 변경 거의 없음 → Offset 허용 (+ 최대 페이지 제한)
│  │  └─ 데이터 변경 빈번 → Offset + 결과 캐싱, 또는 검색 조건 강화로 범위 축소
│  │
│  └─ NO (무한 스크롤, "더 보기", API 연동)
│     └→ 3번으로
│
├─ 3. 데이터 일관성이 중요한가?
│  ├─ YES (금융 거래, 결제 내역 — 한 건도 빠지면 안 됨)
│  │  └→ Cursor 필수
│  │     - 새 데이터 추가되어도 페이지 경계 안 밀림
│  │     - Modern Treasury 전환 이유: 금융 데이터 정합성
│  │
│  └─ NO (피드, 타임라인 — 약간 중복/누락 허용)
│     └→ Cursor 권장 (성능 이점)
│
└─ 4. 정렬 기준이 인덱스에 있는가?
   ├─ YES → Cursor (WHERE id < :last_id) = 인덱스로 바로 점프
   └─ NO → 정렬 기준을 인덱스에 추가하거나, 복합 커서 사용
          (예: ORDER BY created_at DESC, id DESC
           → WHERE (created_at, id) < (:last_at, :last_id))
```

### 성능 비교

```
Offset:  SELECT * FROM payment ORDER BY id DESC LIMIT :offset, :size
         → O(offset + size) — 뒤로 갈수록 선형 증가

Cursor:  SELECT * FROM payment WHERE id < :last_id ORDER BY id DESC LIMIT :size
         → O(size) — 항상 일정

         페이지 1    페이지 100   페이지 5000
Offset:   5ms        200ms       10초+
Cursor:   5ms        5ms         5ms
```

### 데이터 일관성 문제

```
시점 T1: [A, B, C, D, E] → 페이지1(Offset 0,2) = [A, B]
시점 T2: F 추가 → [F, A, B, C, D, E]

Offset (페이지2 요청: LIMIT 2,2):
  → [C, D] ... B를 건너뜀! (F 추가로 B가 밀림)

Cursor (B 이후 요청: WHERE id < B.id):
  → [C, D] ✅ 정확
```

### 복합 커서 (created_at + id)

```sql
-- 단순 커서 (PK만 사용)
WHERE id < :last_id ORDER BY id DESC

-- 복합 커서 (생성일 + PK — 시간순 정렬 필요 시)
WHERE (created_at, id) < (:last_created_at, :last_id)
ORDER BY created_at DESC, id DESC

-- 또는 동등한 표현:
WHERE created_at < :last_created_at
   OR (created_at = :last_created_at AND id < :last_id)
```

## 선택지별 요약

| 선택지 | 쓰는 조건 | 장점 | 단점 | 실무 예시 |
|--------|-----------|------|------|-----------|
| Offset | 소규모, 랜덤 접근 필요 | 구현 간단, 페이지 번호 | 뒤 페이지 느림, 데이터 이동 | 관리자 페이지 |
| Cursor (Keyset) | 대규모, 순차 탐색 | 항상 O(1), 일관성 | 랜덤 접근 불가 | 고객 API, 피드 |
| 복합 커서 | 정렬 기준이 PK가 아닐 때 | 유연한 정렬 | 구현 복잡도 증가 | 최신순 결제 내역 |

## 내가 겪은/학습한 케이스
- (2026-03-28) 결제 내역 조회: Offset→Cursor 전환의 성능 차이 학습. 금융 데이터는 정합성 때문에 Cursor 필수. Modern Treasury 사례.

## 면접 답변 핵심
> "Offset은 뒤 페이지일수록 O(N)으로 느려지고, 실시간 데이터 추가 시 중복/누락이 발생합니다. Cursor 기반은 항상 O(1)이고 데이터 일관성도 보장되어, 특히 금융 데이터처럼 한 건도 빠지면 안 되는 경우 필수입니다. 다만 랜덤 페이지 접근이 필요한 백오피스에는 Offset이 적합합니다."
