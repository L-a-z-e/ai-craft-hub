# ADR-0007: 스킬 버전 관리 전략

- **상태**: Accepted
- **일자**: 2026-04-02
- **결정자**: L-a-z-e

## Context

마켓플레이스에서 스킬이 공유·거래되려면 버전 관리가 필수이다. 소비자는 업데이트의 영향을 파악해야 하고, 게시된 스킬의 내용이 무단 변경되지 않아야 신뢰를 유지할 수 있다.

요구사항:
1. 변경의 영향 범위를 버전 번호로 표현
2. 게시된 버전의 immutability 보장
3. 작성자의 자유로운 반복 작업 (DRAFT) 허용
4. 변경 이력(changelog) 기록

## Decision

### 1. Semantic Versioning (major.minor.patch)

SemVer 2.0.0 형식 채택. 스킬 도메인에 맞게 bump 기준 정의:

| Bump | 기준 | 예시 |
|------|------|------|
| **Major** (X.0.0) | 출력 포맷 변경, 컴포넌트 제거, 필수 입력 변경 | 1.2.3 → 2.0.0 |
| **Minor** (x.Y.0) | 새 컴포넌트 추가, 선택적 기능 확장, 예시 추가 | 1.2.3 → 1.3.0 |
| **Patch** (x.y.Z) | 오타 수정, 문구 개선, 형식 변경 없는 리팩토링 | 1.2.3 → 1.2.4 |

### 2. 수동 생성 + 시스템 bump 제안

- 작성자가 명시적으로 "새 버전 생성" 트리거
- 시스템이 변경 내용 기반으로 bump 유형 제안 (최종 결정은 작성자)
- 초기 버전: 0.1.0 (DRAFT 생성 시). 첫 게시: 1.0.0

### 3. 버전 Immutability

- **DRAFT**: 자유롭게 편집 가능. 버전 생성 없이 내용 수정
- **PUBLISHED**: 게시 시 현재 내용을 `SkillVersion` 레코드로 스냅샷. 이후 content 수정 불가
- 재편집: PUBLISHED → DRAFT로 상태 되돌리기 → 편집 → 새 버전으로 재게시
- DB 제약: `UNIQUE(skill_id, version)` — 동일 버전 번호 중복 불가

### 4. Changelog

- 버전 생성 시 자유 형식 Markdown 텍스트로 변경 내용 기록
- 필수 아닌 권장 사항
- `SkillVersion.changelog` 필드에 저장

### 5. 상태 전이 + 버전 생성 흐름

```
[DRAFT] --publish()--> [PUBLISHED] --archive()--> [ARCHIVED]
   ^                       |                          |
   |                       |                          |
   +--- revertToDraft() ---+--- revertToDraft() ------+

publish() 시:
  1. 게시 요구사항 검증 (필수 필드, PROMPT 컴포넌트 존재)
  2. 현재 내용 → SkillVersion 스냅샷 생성
  3. status = PUBLISHED
```

## Alternatives

| 옵션 | 장점 | 단점 |
|------|------|------|
| SemVer 수동 + 제안 (선택) | 작성자가 의미 제어, 업계 표준 | SemVer 이해 필요 |
| 자동 증분 (1, 2, 3...) | 단순 | 영향 범위 파악 불가 |
| SemVer 완전 자동 (diff 기반) | 자동화 | 프롬프트 diff로 의미 판단 불가능 |
| Calendar versioning | 시간 파악 용이 | 변경 범위 정보 없음 |

## Trade-offs

- ✅ 소비자가 버전 번호로 업데이트 영향 판단 가능
- ✅ Immutability로 마켓플레이스 신뢰 유지
- ✅ DRAFT 모드에서 자유 반복 → 버전 과다 생성 방지
- ⚠️ 작성자 SemVer 이해 필요. 완화: UI에서 bump 유형별 설명 + 시스템 제안
- ⚠️ 재편집 시 DRAFT 복귀 필요 → UX 단계 추가. 완화: "편집" 버튼이 자동으로 DRAFT 전환

## Implementation

1. `SemanticVersion` Value Object: 파싱, 비교, bump 메서드
2. `SkillVersion` Entity: skillId, version, content, changelog, createdAt
3. `SkillDomainService`: 상태 전이 검증, 게시 요구사항, 버전 스냅샷 로직
4. DB: `skill_versions` 테이블 + UNIQUE(skill_id, version) 제약
5. API: `POST /api/v1/skills/{id}/versions` (changelog 포함)

## References

- [Semantic Versioning 2.0.0](https://semver.org/)
- [npm Versioning](https://docs.npmjs.com/about-semantic-versioning) — 유사 버전 관리 사례
- ADR-0006 (SKILL.md Format) — version 필드 명세
