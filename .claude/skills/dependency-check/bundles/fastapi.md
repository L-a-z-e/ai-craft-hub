# FastAPI 의존성 추가 체크리스트

## 확인 파일
- `ai-service/pyproject.toml` — 의존성 정의
- `.claude/rules/tech-stack.md` — 현재 스택 버전

## 호환성 체크리스트

### 필수 확인 항목
1. **Python 버전 호환**
   - Python 3.13+ 지원 여부 (3.13에서 deprecation된 API 사용하는 라이브러리 주의)
2. **Pydantic v2 호환**
   - Pydantic v1 전용 라이브러리는 v2에서 깨짐
   - `pydantic.v1` 호환 레이어 사용 여부 확인
3. **async 지원**
   - sync-only 라이브러리는 FastAPI async 환경에서 blocking 유발
   - async 대안이 있는지 확인

### 검색 쿼리 패턴
```
{라이브러리명} Python 3.13 compatibility
{라이브러리명} Pydantic v2 support
{라이브러리명} async support
```

### 확인 소스
1. PyPI 페이지 → `Requires-Python` 필드
2. GitHub issues → "{라이브러리} + Python 3.13"
3. 공식 문서 changelog

## 알려진 주의사항

### ruff + mypy 설정
- ruff: target `py313`, line-length 120
- mypy: strict mode + Pydantic plugin 필수

### 이미 검증된 호환 버전
(ai-service 구현 시 기록 추가 예정)
