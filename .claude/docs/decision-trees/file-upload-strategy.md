# 파일 업로드 전략

## 언제 이 판단이 필요한가
- 사용자가 파일을 서버에 업로드해야 할 때
- 파일 크기, 동시 업로드 수, 재개 요구에 따라 전략이 달라짐
- 면접에서 "대용량 파일 업로드 어떻게 처리?" 질문 시

---

## 판단 기준 (순서대로 체크)

```
파일 업로드가 필요하다 → 어떤 방식?
│
├─ [1] 파일 크기가 얼마인가?
│   ├─ ~5MB (썸네일, 문서)
│   │  └→ Server-side Upload (MultipartFile)
│   │     - 가장 간단, 서버에서 검증 후 저장
│   │     - 이 크기에선 스레드 점유가 문제되지 않음
│   │
│   ├─ 5MB ~ 100MB (이미지 다수, 짧은 영상)
│   │  └→ Presigned URL (단일 PUT)
│   │     - 서버 무상태 유지, S3 직접 업로드
│   │     - 실패 시 전체 재업로드 (100MB 이하라 허용 가능)
│   │
│   └─ 100MB+ (영상, 대용량 데이터)
│      └→ Multipart 또는 tus → [2]번으로
│
├─ [2] AWS 인프라 기반인가?
│   ├─ YES → S3 Multipart + Presigned URL
│   │   - 파트 크기: 16-64MB, 최대 10,000파트 (5TB)
│   │   - 병렬 5-10개 동시 업로드
│   │   - 파트 단위 재시도, ETag 무결성 검증
│   │   - Lifecycle 규칙으로 미완료 업로드 자동 삭제 필수
│   │
│   └─ NO (멀티 클라우드 / 자체 스토리지) → tus Protocol
│       - 바이트 단위 재개 (S3 Multipart는 파트 단위만)
│       - 스토리지 무관, IETF 표준 진행 중
│       - Cloudflare Stream, Vimeo 등이 채택
│
├─ [3] 추가 최적화 필요?
│   ├─ 업로드 속도 개선
│   │  └→ S3 Transfer Acceleration (최대 61% 단축)
│   │     + 적응형 chunk 크기 (네트워크에 따라 동적 조정)
│   │
│   ├─ 동시 업로드 수 제한
│   │  └→ Bulkhead 패턴 (Resilience4j, maxConcurrent)
│   │     + Rate Limiting (사용자당 시간당 횟수/용량)
│   │
│   └─ 클라이언트 사이드 최적화
│      └→ 이미지: WebP 압축 (Web Worker에서 처리)
│         + Progress UI (onprogress 이벤트)
│         + 병렬 업로드 (Promise.all)
│
└─ [4] 보안
    ├─ Presigned URL 만료: 5-15분 (짧을수록 안전)
    ├─ signableHeaders에 Content-Type, Content-Length 포함
    └─ 업로드 후 Lambda trigger로 악성 파일 검사 (magic number 검증)
```

## 선택지별 요약

| 선택지 | 쓰는 조건 | 장점 | 단점 | 실무 예시 |
|--------|-----------|------|------|-----------|
| Server-side Upload | ~5MB, 소량 | 가장 간단, 서버에서 즉시 검증 | 스레드 점유, 대용량 불가 | 프로필 이미지 |
| Presigned URL | 5-100MB | 서버 무상태, S3 대역폭 직접 활용 | 실패 시 전체 재전송, 사후 검증 필요 | 올리브영 이미지 업로드 |
| S3 Multipart + Presigned | 100MB+, AWS | 파트별 재시도, 병렬, 5TB까지 | AWS 종속, 미완료 비용 누수 | 우아한형제들 대용량 파일 |
| tus Protocol | 100MB+, 멀티클라우드 | 바이트 단위 재개, 표준화 | 서버 측 tus 구현 필요 | Cloudflare Stream, Vimeo |

## 면접 핵심 문장
> "파일 크기에 따라 단계적으로 선택합니다. 5MB 이하는 서버 경유, 그 이상은 Presigned URL로 서버를 무상태로 유지하고, 100MB 이상은 Multipart로 분할하여 병렬 업로드 + 파트별 재시도로 안정성을 확보합니다. 핵심은 서버가 파일 바이너리를 만지지 않는 것입니다."

## 내가 겪은/학습한 케이스
- (2026-03-28) 실시간 스트리밍 파이프라인 시나리오: 4GB 영상 업로드 → S3 Multipart Presigned URL 선택. 64MB × 63파트 병렬 5개. 서버는 URL 발급만 (~ms). 미완료 업로드 Lifecycle 7일 자동 삭제 설정. 우형/올리브영/아임웹 사례 기반.
