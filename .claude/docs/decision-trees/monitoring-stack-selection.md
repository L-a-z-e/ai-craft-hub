# Decision Tree: 메트릭/시각화/알림 스택 선택

## 언제 이 판단이 필요한가
- 서비스 모니터링 시스템을 새로 구축하거나 전환할 때
- SaaS(Datadog 등) vs 자체구축(Prometheus 등)을 결정할 때
- 기존 모니터링이 규모를 감당 못 하거나 비용이 급증할 때

## 핵심 개념: 3가지 축

```
모니터링 스택 = 메트릭 수집 + 시각화 + 알림

  메트릭 수집: "숫자 데이터를 모은다" (성공률, 응답시간, TPS)
  시각화:     "그래프로 보여준다" (대시보드)
  알림:       "이상 시 사람에게 알린다" (Slack, 전화)

  이 3가지를 한 제품이 다 하거나 (SaaS: Datadog),
  각각 다른 도구를 조합하거나 (오픈소스: Prometheus+Grafana+Alertmanager)
```

## 판단 기준 (순서대로 체크)

```
모니터링 스택을 어떻게 구성할 것인가?
│
├─ [1] 팀에 전담 인프라/SRE 인력이 있는가?
│  │
│  ├─ NO (개발자가 직접 운영)
│  │  │
│  │  ├─ 예산 여유 있음
│  │  │  └→ SaaS All-in-one (아래 [A] 참조)
│  │  │     설치/관리 불필요, 수일 내 도입
│  │  │
│  │  └─ 예산 제한
│  │     ├─ AWS 단일 → CloudWatch (기본 무료, 추가 인프라 불필요)
│  │     └─ 기타 → Prometheus + Grafana (무료, 최소한의 운영)
│  │
│  └─ YES (전담 인력 있음)
│     └→ [2]번으로
│
├─ [2] 인프라 환경은?
│  │
│  ├─ Kubernetes 기반
│  │  └→ Prometheus 기반 자체구축 ★ (K8s 사실상 표준)
│  │     → [3]번으로 세부 선택
│  │
│  ├─ AWS 단일 클라우드 (K8s 아님)
│  │  └→ CloudWatch + 부족분 Prometheus 보완
│  │     - AWS 리소스 자동 메트릭 수집
│  │     - 커스텀 메트릭이 많아지면 비용 주의
│  │
│  └─ 멀티클라우드 / 하이브리드
│     ├─ 운영 역량 충분 → Prometheus 기반 (클라우드 무관)
│     └─ 운영 부담 줄이고 싶음 → Datadog (600+ integration)
│
├─ [3] Prometheus 기반일 때, 메트릭 규모는?
│  │
│  ├─ 소규모 (~1,000만 활성 시리즈)
│  │  └→ Prometheus 단독으로 충분
│  │     + Grafana (시각화)
│  │     + Alertmanager (알림)
│  │
│  ├─ 중규모 (1,000만~1억 시리즈) 또는 장기 보관 필요
│  │  └→ Prometheus + VictoriaMetrics (장기 저장소)
│  │     - Prometheus 호환, RAM/Disk 절약
│  │     - 또는 Grafana Mimir (Grafana 생태계 통일 시)
│  │
│  └─ 대규모 (1억+ 시리즈)
│     └→ VictoriaMetrics 클러스터 또는 Grafana Mimir
│        - 수평 확장 네이티브 지원
│
├─ [4] 알림/온콜 관리 수준은?
│  │
│  ├─ 기본 Slack 알림이면 충분
│  │  └→ Alertmanager (무료, Prometheus 기본)
│  │
│  ├─ On-call 스케줄링 + 에스컬레이션 필요
│  │  ├─ 예산 있음 → PagerDuty ($21+/user/mo, 업계 표준)
│  │  └─ 예산 제한 → Grafana OnCall (Cloud IRM, $20/user/mo)
│  │
│  └─ 대규모 조직, 복잡한 정책
│     └→ PagerDuty Business ($41/user/mo)
│        - Audit trail, 규정 준수
│        - 700+ integration
│
└─ [A] SaaS All-in-one 선택 시
   │
   ├─ 멀티클라우드 + integration 최다 필요
   │  └→ Datadog
   │     - 600+ integration, 강력한 APM
   │     - ⚠️ 비용 폭탄 주의 (custom metrics가 청구서 52%)
   │     - 한국 사례: 올리브영 (MSA 전환 시 전면 도입)
   │
   ├─ 예측 가능한 비용 + APM 중심
   │  └→ New Relic
   │     - 100GB/월 무료, 사용자 수 기반 과금
   │     - Datadog보다 비용 예측 쉬움
   │
   ├─ AI 자동 root cause 분석 + 데이터 주권
   │  └→ Dynatrace
   │     - Davis AI 자동 분석 (가장 강력)
   │     - Self-managed 옵션 (금융권 데이터 주권)
   │     - 가장 비쌈 ($74/8GB/host)
   │
   └─ 오픈소스 + All-in-one 원함
      └→ SigNoz
         - OpenTelemetry 네이티브, ClickHouse 기반
         - Self-host 가능, 비용 절감
         - 성숙도는 아직 낮음 (Datadog/Grafana 대비)
```

## SaaS vs 자체구축 트레이드오프

| 기준 | SaaS (Datadog 등) | 자체구축 (Prometheus+Grafana) |
|------|------|------|
| 초기 비용 | 낮음 (즉시 시작) | 높음 (구축+학습) |
| 운영 비용 | 사용량 비례 증가 (예측 어려움) | 인프라 비용만 (예측 가능) |
| 5년 TCO | 규모 커지면 비쌈 | 규모 커져도 선형 증가 |
| 운영 부담 | 없음 | 높음 (전담 인력) |
| 커스터마이징 | 제한적 | 완전 자유 |
| 데이터 주권 | 벤더 클라우드 종속 | 자체 보유 |
| 벤더 락인 | 높음 | 없음 |

## 선택지별 요약

| 선택지 | 쓰는 조건 | 장점 | 단점 | 실무 예시 |
|--------|-----------|------|------|-----------|
| Prometheus+Grafana+Alertmanager | K8s 기반, 운영 역량 있음, 비용 최소화 | 무료, K8s 표준, 거대한 생태계 | 수평 확장 불가(단독 시), 장기 저장 별도 | 배달의민족, 마이리얼트립, 코인원 |
| + VictoriaMetrics | 위 + 장기 보관/고성능 필요 | Prometheus 호환 + 수평 확장 + 압축 효율 | 커뮤니티 작음 | — |
| + Grafana Mimir | 위 + Grafana 생태계 통일 | 1B+ series 확장, 멀티 테넌시 | 운영 복잡도 높음 | 핀다 (LGTM 스택) |
| CloudWatch | AWS 단일, 소규모, 빠른 시작 | AWS 자동 통합, 관리 최소 | AWS 종속, 커스텀 비쌈, 대시보드 빈약 | AWS 초기 스타트업 |
| Datadog | 전담팀 없음, 예산 있음, 멀티클라우드 | 설치 불필요, 600+ 통합, AI 탐지 | 비용 폭탄 위험, 벤더 락인 | 올리브영 |
| New Relic | 예측 가능 비용, APM 중심 | 100GB 무료, 과금 투명 | 사용자당 비쌈, 커스터마이징 제한 | — |
| PagerDuty | 대규모 온콜 관리 | 성숙한 에스컬레이션, 700+ 통합 | 고비용, 소규모에 과함 | — |

## 면접 답변 핵심

> "모니터링 스택은 팀 역량과 규모로 결정합니다. K8s 환경에 전담 인력이 있으면 Prometheus+Grafana가 비용 대비 최적이고, 전담팀 없이 빠른 도입이 필요하면 Datadog 같은 SaaS를 고려합니다. 다만 SaaS는 규모가 커지면 비용이 급증할 수 있어서, 장기적으로는 자체구축으로 전환하는 사례도 많습니다. 핵심은 현재 팀 상황에 맞는 선택을 하되, 확장 계획을 함께 제시하는 것입니다."

## 내가 겪은/학습한 케이스
- (2026-03-27) 거래 로그 모니터링 시나리오: 일 100만 건(12 TPS), K8s 가정 → Prometheus+Grafana+Alertmanager 선택. 비용 0, K8s 표준. 10배 성장 시 VictoriaMetrics 추가 계획.
