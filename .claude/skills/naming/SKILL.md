# Naming

클래스, 함수, 변수, 파일, 패키지 등 이름을 지을 때 참조하는 가이드.

## 판단 흐름

```
1. 어떤 스택인가?
   → Kotlin (server)   → bundles/kotlin.md
   → TypeScript (web)  → bundles/typescript.md (추후)
   → Python (ai)       → bundles/python.md (추후)

2. 어떤 레이어/역할인가?
   → Hexagonal 구성요소 (Controller, UseCase, Port, Adapter 등)
     → bundles/hexagonal-components.md
   → 테스트 코드
     → bundles/test.md

3. DDD 전술 패턴인가?
   → Entity, Value Object, Aggregate, Command, Event, Exception
     → bundles/ddd.md
```

## 공통 원칙
- 이름만으로 역할을 알 수 있어야 한다
- 축약어 금지 (usr ❌ → user ✅), 단 업계 표준 약어는 허용 (id, url, dto)
- 2글자 약어는 전부 대문자 (IO, ID), 3글자 이상은 첫 글자만 (Xml, Http)

## 금지
- 의미 없는 이름 (data, info, temp, item, obj, manager, handler, helper, utils)
- 타입명 반복 (userList ❌ → users ✅)
- 헝가리안 표기법 (strName ❌, iCount ❌)
