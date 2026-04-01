# 코드 리뷰 프로세스

## 셀프 리뷰 (PR 생성 전 필수)

PR을 열기 전에 아래 체크리스트를 확인한다:

### 가독성
- [ ] 네이밍이 명확하고 일관적인가 (`userProfile`, not `data` or `temp`)
- [ ] 메서드가 50줄 이내인가
- [ ] 중첩 깊이가 3단계 이내인가
- [ ] 매직 넘버 없이 상수로 추출했는가

### 아키텍처 (Hexagonal)
- [ ] Domain 레이어에 Spring/JPA 어노테이션이 없는가
- [ ] Port 인터페이스가 Application 레이어에 위치하는가
- [ ] Adapter가 Port를 구현하는가
- [ ] JPA Entity와 Domain Model이 분리되어 있는가

### 성능
- [ ] N+1 쿼리가 없는가 (Fetch Join, @EntityGraph 사용)
- [ ] 쿼리 조건에 인덱스가 존재하는가
- [ ] 리스트 엔드포인트에 페이지네이션이 적용되었는가
- [ ] 불필요한 SELECT * / findAll()이 없는가

### 보안
- [ ] SQL Injection 위험이 없는가 (파라미터화된 쿼리만 사용)
- [ ] XSS 위험이 없는가 (사용자 입력 sanitize/escape)
- [ ] 인증 필요 엔드포인트에 적절한 가드가 있는가

### 테스트
- [ ] 새 코드에 대응하는 테스트가 있는가
- [ ] 엣지 케이스가 커버되는가 (null, empty, 경계값)
- [ ] 테스트 이름이 `should_{결과}_when_{조건}` 패턴인가

---

## AI 리뷰 (reviewer agent)

**Conventional Comments** 라벨을 사용하여 구조화된 피드백을 제공한다:

| 라벨 | 용도 | Blocking? |
|------|------|-----------|
| `praise:` | 잘 작성된 코드 하이라이트 | - |
| `suggestion:` | 근거가 있는 개선 제안 | 상황에 따라 |
| `issue:` | 반드시 수정해야 하는 문제 | **Yes** |
| `nitpick:` | 스타일 선호, 중요하지 않음 | No |
| `question:` | 의도 확인 필요 | No |

### 항상 Blocking
- Hexagonal 아키텍처 위반 (Domain이 프레임워크에 의존)
- 새 동작에 대한 테스트 누락
- 보안 취약점

### 예시

```
issue: Domain 모델 `Skill.kt`에서 `jakarta.persistence.Entity`를 import하고 있음.
Domain 레이어는 프레임워크 독립적이어야 함.
JPA 어노테이션을 adapter 레이어의 `SkillJpaEntity.kt`로 이동 필요.
```
