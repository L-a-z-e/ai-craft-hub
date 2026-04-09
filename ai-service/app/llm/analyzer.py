"""Claude API 기반 스킬 품질 분석."""

import json
import logging

import anthropic

from app.core.config import settings
from app.models.quality import (
    AnalyzeRequest,
    AnalyzeResponse,
    QualityBreakdown,
    RawQualityBreakdown,
)

logger = logging.getLogger(__name__)

QUALITY_ANALYSIS_TOOL = {
    "name": "submit_quality_analysis",
    "description": "스킬 품질 분석 결과를 제출한다. 반드시 reasoning을 먼저 작성한 후 점수를 매겨라.",
    "input_schema": {
        "type": "object",
        "properties": {
            "reasoning": {
                "type": "string",
                "description": "각 평가 기준별 관찰 결과와 점수 근거를 상세히 서술",
            },
            "structure": {
                "type": "integer",
                "enum": [1, 2, 3, 4, 5],
                "description": "구조 점수 (1~5)",
            },
            "clarity": {
                "type": "integer",
                "enum": [1, 2, 3, 4, 5],
                "description": "명확성 점수 (1~5)",
            },
            "completeness": {
                "type": "integer",
                "enum": [1, 2, 3, 4, 5],
                "description": "완성도 점수 (1~5)",
            },
            "reusability": {
                "type": "integer",
                "enum": [1, 2, 3, 4, 5],
                "description": "재사용성 점수 (1~5)",
            },
            "best_practices": {
                "type": "integer",
                "enum": [1, 2, 3, 4, 5],
                "description": "모범 사례 점수 (1~5)",
            },
            "suggestions": {
                "type": "array",
                "items": {"type": "string"},
                "maxItems": 3,
                "description": "구체적 개선 제안 (최대 3개)",
            },
        },
        "required": [
            "reasoning",
            "structure",
            "clarity",
            "completeness",
            "reusability",
            "best_practices",
            "suggestions",
        ],
    },
}

SYSTEM_PROMPT = """당신은 AI 스킬/하네스 품질 분석 전문가입니다.
주어진 스킬을 아래 5가지 기준으로 평가하세요. 반드시 reasoning에 근거를 먼저 서술한 후 점수를 매기세요.

## 평가 기준 및 Rubric

### 1. 구조 (structure)
- 1점: 단일 텍스트 블록, 컴포넌트 미분리
- 2점: 컴포넌트 분리 시도했으나 역할 모호
- 3점: 컴포넌트별 역할 구분 명확
- 4점: 체계적 분리 + 컴포넌트 간 의존 관계 정의
- 5점: 완벽 분리 + 재사용 가능 구조 + 확장 포인트 존재

### 2. 명확성 (clarity)
- 1점: 지시가 모호하여 다양한 해석 가능
- 2점: 대략적 의도는 파악 가능하나 세부 불명확
- 3점: 명확한 지시 + 예시 일부 제공
- 4점: 상세한 지시 + 입출력 예시 + 엣지케이스 언급
- 5점: 모호함 제로 + 풍부한 예시 + 제약 조건 명시

### 3. 완성도 (completeness)
- 1점: PROMPT만 존재, 기타 컴포넌트 부재
- 2점: 핵심 컴포넌트 존재하나 중요 요소 누락
- 3점: 기본 컴포넌트 구비 (PROMPT + CONTEXT)
- 4점: 필요한 모든 컴포넌트 존재 + 에러 처리 고려
- 5점: 완벽한 컴포넌트 + 테스트 시나리오 + 버전 관리 정보

### 4. 재사용성 (reusability)
- 1점: 특정 상황에만 적용 가능, 하드코딩된 값
- 2점: 일부 파라미터화했으나 대부분 고정
- 3점: 주요 변수 파라미터화, 다른 상황 적용 가능
- 4점: 높은 파라미터화 + 다양한 도메인 적용 가능
- 5점: 완전한 파라미터화 + 플러그인 구조 + 조합 가능

### 5. 모범 사례 (best_practices)
- 1점: 프롬프트 엔지니어링 원칙 미적용
- 2점: 기본적인 지시 구조만 존재
- 3점: 역할 부여, 출력 형식 지정, 기본 프레이밍
- 4점: Chain-of-Thought, Few-shot, 체계적 프레이밍
- 5점: 최신 기법 적용 + 안전장치 + 평가 기준 내장

## 평가 절차
1. 스킬의 제목, 설명, 각 컴포넌트를 주의 깊게 읽는다
2. 각 기준별로 관찰된 특성을 reasoning에 기록한다
3. rubric에 가장 맞는 점수를 부여한다
4. 최대 3개의 구체적이고 실행 가능한 개선 제안을 한국어로 작성한다

반드시 submit_quality_analysis 도구를 사용하여 결과를 제출하세요."""

_anthropic_client: anthropic.AsyncAnthropic | None = None


def _get_anthropic_client() -> anthropic.AsyncAnthropic:
    """Anthropic 클라이언트 싱글턴."""
    global _anthropic_client  # noqa: PLW0603
    if _anthropic_client is None:
        _anthropic_client = anthropic.AsyncAnthropic(api_key=settings.anthropic_api_key)
    return _anthropic_client


def _normalize_score(score: int) -> float:
    """정수 1~5를 0.0~1.0으로 정규화한다."""
    return (score - 1) / 4


FALLBACK_RESPONSE = AnalyzeResponse(
    score=0.5,
    breakdown=QualityBreakdown(
        structure=0.5,
        clarity=0.5,
        completeness=0.5,
        reusability=0.0,
        best_practices=0.0,
    ),
    suggestions=[],
    reasoning="",
)


def _build_user_message(request: AnalyzeRequest) -> str:
    """분석 대상 스킬 정보를 사용자 메시지로 변환한다."""
    parts = [
        f"# {request.title}",
        f"\n## 설명\n{request.description}",
    ]
    if request.tags:
        parts.append(f"\n## 태그\n{', '.join(request.tags)}")
    if request.components:
        parts.append("\n## 컴포넌트")
        for comp in request.components:
            parts.append(f"\n### [{comp.type}]\n{comp.content}")
    return "\n".join(parts)


async def analyze_quality(request: AnalyzeRequest) -> AnalyzeResponse:
    """Claude API로 스킬 품질을 분석한다. 실패 시 fallback 반환."""
    if not settings.anthropic_api_key:
        logger.warning("ANTHROPIC_API_KEY가 설정되지 않았습니다. fallback 점수를 반환합니다.")
        return FALLBACK_RESPONSE

    try:
        client = _get_anthropic_client()
        response = await client.messages.create(  # type: ignore[call-overload]
            model=settings.claude_model,
            max_tokens=2048,
            temperature=0,
            system=SYSTEM_PROMPT,
            tools=[QUALITY_ANALYSIS_TOOL],
            tool_choice={"type": "tool", "name": "submit_quality_analysis"},
            messages=[{"role": "user", "content": _build_user_message(request)}],
        )

        # tool_use 블록에서 결과 추출
        for block in response.content:
            if block.type == "tool_use" and block.name == "submit_quality_analysis":
                result = block.input
                raw_breakdown = RawQualityBreakdown(
                    structure=int(result["structure"]),
                    clarity=int(result["clarity"]),
                    completeness=int(result["completeness"]),
                    reusability=int(result["reusability"]),
                    best_practices=int(result["best_practices"]),
                )
                breakdown = QualityBreakdown(
                    structure=_normalize_score(raw_breakdown.structure),
                    clarity=_normalize_score(raw_breakdown.clarity),
                    completeness=_normalize_score(raw_breakdown.completeness),
                    reusability=_normalize_score(raw_breakdown.reusability),
                    best_practices=_normalize_score(raw_breakdown.best_practices),
                )
                scores = [
                    breakdown.structure,
                    breakdown.clarity,
                    breakdown.completeness,
                    breakdown.reusability,
                    breakdown.best_practices,
                ]
                score = sum(scores) / len(scores)
                return AnalyzeResponse(
                    score=round(score, 4),
                    breakdown=breakdown,
                    suggestions=result.get("suggestions", [])[:3],
                    reasoning=result.get("reasoning", ""),
                )

        logger.warning("Claude 응답에 tool_use 블록이 없습니다. fallback 반환.")
        return FALLBACK_RESPONSE

    except anthropic.APIError:
        logger.exception("Claude API 호출 실패")
        return FALLBACK_RESPONSE
    except (KeyError, ValueError, json.JSONDecodeError):
        logger.exception("Claude 응답 파싱 실패")
        return FALLBACK_RESPONSE
