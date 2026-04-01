# 영상 품질 측정 전략

## 언제 이 판단이 필요한가
- 트랜스코딩 결과의 품질을 정량적으로 측정해야 할 때
- "어느 bitrate에서 충분한 품질인가"를 자동 판단해야 할 때
- QoE(Quality of Experience) 모니터링이 필요할 때
- 면접에서 "품질을 어떻게 측정?" 질문 시

---

## 판단 기준 (순서대로 체크)

```
영상 품질을 측정해야 한다 → 어떤 메트릭?
│
├─ [1] 인코딩 품질 측정 (원본 vs 인코딩 결과)
│   │
│   ├─ 정확도 최우선 + 연산 시간 충분?
│   │  └→ VMAF (Netflix+USC 개발)
│   │     - ML 기반, 인간 주관 평가와 가장 높은 상관관계
│   │     - 목표 점수: 93-95 (6 VMAF = 1 JND)
│   │     - 연산 비용 높음 (GPU 가속 가능: VMAF-CUDA)
│   │     - Netflix Per-Title Encoding의 기준 메트릭
│   │
│   ├─ 적당한 정확도 + 빠른 계산?
│   │  └→ SSIM (Structural Similarity Index)
│   │     - 밝기/대비/구조 3가지 비교, 0-1 범위
│   │     - VMAF보다 가볍지만 정확도 낮음
│   │     - 빠른 스크리닝/1차 필터에 적합
│   │
│   └─ 가장 빠른 계산?
│      └→ PSNR (Peak Signal-to-Noise Ratio)
│         - 픽셀 값 비교, 가장 오래된 메트릭
│         - 인간 지각과 상관관계 가장 낮음
│         - CI/CD 파이프라인에서 빠른 체크용
│
├─ [2] 시청자 경험 측정 (QoE — 실제 재생 품질)
│   │
│   │  인코딩 품질과 별개로, "시청자가 실제로 경험하는 품질"
│   │
│   ├─ 핵심 지표:
│   │  ├─ Video Startup Time: 재생 버튼 → 첫 프레임 (목표: < 2초)
│   │  ├─ Rebuffering Ratio: 시청 중 버퍼링 비율 (목표: < 1%, 우수: 0.5% 이하)
│   │  ├─ Playback Failure Rate: 재생 시작 실패율 (목표: < 0.1%)
│   │  └─ Live Latency: 실제 발생 대비 시청 지연 (LL-HLS: 2-5초)
│   │
│   └─ 시청자 이탈 상관관계:
│      - 2초 이상 rebuffering 1회 → 이탈 시작
│      - 급격한 화질 하향 전환 → 불만
│      - Startup 3초 초과 → 이탈률 급증
│
└─ [3] 모니터링 아키텍처
    ├─ Player SDK → 이벤트 수집 (startup, buffer, error, quality switch)
    ├─ Analytics Pipeline (Kafka/Kinesis) → 실시간 집계
    ├─ Dashboard → 알림 규칙 (rebuffering > 1%, startup > 3초)
    └─ CDN 메트릭 연동 (Cache Hit Ratio, Origin 5xx, Edge 응답시간)
```

## 선택지별 요약

| 메트릭 | 용도 | 정확도 | 연산 비용 | 실무 예시 |
|--------|------|--------|----------|-----------|
| VMAF | 인코딩 품질 최종 판정 | 최고 | 높음 | Netflix Per-Title |
| SSIM | 빠른 품질 스크리닝 | 중간 | 낮음 | 1차 필터, CI/CD |
| PSNR | 최소한의 품질 체크 | 낮음 | 최소 | 자동화 파이프라인 |
| QoE 지표 | 실제 시청 경험 | 직접적 | 수집 필요 | 모든 영상 서비스 |

## 면접 핵심 문장
> "인코딩 품질과 시청 경험은 별개로 측정합니다. 인코딩 품질은 VMAF가 가장 정확하고 Netflix의 기준(93-95점)이지만, 시청자 이탈과 직접 연관되는 건 QoE 지표(rebuffering ratio < 1%, startup < 2초)입니다. 둘 다 모니터링해야 합니다."

## 내가 겪은/학습한 케이스
- (2026-03-28) 실시간 스트리밍 파이프라인 시나리오: Netflix Cosmos의 VQS가 VMAF 93-95 기준으로 인코딩 합격 판정. PSNR은 인간 지각과 상관관계 낮아 사용 지양. QoE에서 rebuffering ratio가 시청자 이탈의 가장 강력한 예측 변수.
