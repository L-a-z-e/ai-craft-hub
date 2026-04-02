# ADR-0006: SKILL.md 포맷 명세

- **상태**: Accepted
- **일자**: 2026-04-02
- **결정자**: L-a-z-e

## Context

AI Craft Hub의 핵심 기능인 스킬 import/export는 표준화된 파일 포맷이 필요하다. SKILL.md는 Anthropic과 OpenAI 양사에서 채택한 오픈 스탠다드로, Claude Code의 기존 스킬들(hexagonal-guide, testing 등)도 이 형식을 사용한다.

요구사항:
1. 사용자가 기존 SKILL.md 파일을 그대로 import 가능
2. 내보낸 SKILL.md가 Claude Code 등 외부 도구에서 사용 가능
3. 메타데이터(제목, 버전, 라이선스 등)의 구조적 파싱 가능
4. 마켓플레이스 검색/필터에 필요한 정보 포함

## Decision

### 1. 파일 형식: YAML Frontmatter + Markdown Body

```markdown
---
name: "코드 리뷰 스킬"
description: "Kotlin/Spring Boot 코드 리뷰 체크리스트와 피드백 생성"
version: "1.0.0"
author: "expert-kim"
license: "FREE_OPEN"
category: "prompt-engineering"
tags:
  - "code-review"
  - "kotlin"
model_compatibility:
  - "claude-4"
  - "gpt-5"
---

## Prompt
코드 리뷰 프롬프트 내용...

## Context
프로젝트 컨텍스트 설정...

## Tool
외부 도구 연동 설명...

## Output
출력 형식 정의...

## Examples
사용 예시...

## Test Cases
검증 시나리오...
```

### 2. Frontmatter 필드

| 필드 | 필수 | 타입 | 설명 |
|------|------|------|------|
| name | ✅ | string | 스킬 이름 |
| description | ✅ | string | 스킬 설명 |
| version | ✅ | string (semver) | 시맨틱 버전 |
| author | ✅ | string | 작성자 식별자 |
| license | ✅ | enum string | 라이선스 유형 |
| category | ✅ | string (slug) | 도메인 카테고리 |
| tags | 선택 | string[] | 태그 목록 |
| model_compatibility | 선택 | string[] | 호환 AI 모델 |
| dependencies | 선택 | string[] | 의존 스킬 ID |

### 3. Body 섹션 (H2 헤딩으로 구분)

| 섹션 | 필수 | ComponentType 매핑 | 설명 |
|------|------|-------------------|------|
| `## Prompt` | ✅ (최소 1개) | PROMPT | 핵심 프롬프트 |
| `## Context` | 선택 | CONTEXT | 컨텍스트 설정 |
| `## Tool` | 선택 | TOOL | 외부 도구 연동 |
| `## Output` | 선택 | OUTPUT | 출력 형식 |
| `## Examples` | 선택 | (별도 저장) | 사용 예시 |
| `## Test Cases` | 선택 | (별도 저장) | 검증 케이스 |

### 4. 파서 아키텍처 (Hexagonal)

- **Application Port**: `SkillMdParserPort` — `parse(content: String)`, `generate(skill, components)`
- **Adapter**: `SkillMdParserAdapter` — SnakeYAML(Spring Boot 번들) + regex body splitting

### 5. Anthropic/OpenAI 호환성

| AI Craft Hub | Anthropic SKILL.md | 호환 |
|----|----|----|
| name | name (frontmatter) | 1:1 |
| description | description (frontmatter) | 1:1 |
| version | N/A | 확장 필드 (표준 파서가 무시) |
| author | N/A | 확장 필드 |
| license | N/A | 확장 필드 |
| Prompt 섹션 | body content | body에 매핑 |
| Tool 섹션 | body subsection | 부분 일치 |

Import 시: 알 수 없는 frontmatter 키는 무시. 최소 name + description만 있으면 import 가능.
Export 시: 모든 확장 필드 포함. 표준 파서는 알 수 없는 키를 무시하므로 호환성 유지.

## Alternatives

| 옵션 | 장점 | 단점 |
|------|------|------|
| YAML frontmatter + MD (선택) | 표준 호환, 기존 도구 지원, human-readable | 2-pass 파싱 필요 |
| 순수 YAML | 단일 파서, 엄격한 스키마 | 긴 프롬프트 가독성 떨어짐, 비표준 |
| 순수 Markdown | 가장 단순 | 메타데이터 추출 불안정, 비표준 |
| JSON | 프로그래밍 편의 | human-editable 불가, Git diff 불량 |

## Trade-offs

- ✅ Anthropic/OpenAI SKILL.md 표준과 완전 호환
- ✅ SnakeYAML이 Spring Boot에 번들 — 추가 의존성 불필요
- ✅ Markdown body로 리치 포맷 지원 (코드 블록, 표 등)
- ⚠️ 2-pass 파싱 복잡성 (frontmatter 분리 + body 섹션 분할). 잘 테스트된 regex로 완화
- ⚠️ frontmatter 스키마 진화 시 하위 호환 필요. 새 필드는 선택으로 추가

## Implementation

1. `SkillMdParserPort` 인터페이스: `craft/application/port/outbound/`
2. `SkillMdParserAdapter` 구현: `craft/adapter/outbound/parser/`
3. 파싱 알고리즘: `---` 구분자 → SnakeYAML → `## ` 헤딩 split
4. 클라이언트 파서: `gray-matter` (npm) + 동일 섹션 파싱 로직
5. 테스트 리소스: `src/test/resources/skillmd/` (valid, invalid, edge case 샘플)

## References

- [Anthropic SKILL.md Standard](https://docs.anthropic.com/en/docs/agents-and-tools/claude-code/skills)
- 프로젝트 내 SKILL.md 예시: `.claude/skills/hexagonal-guide/SKILL.md`
- ADR-0007 (Version Control Strategy) — version 필드 규칙
