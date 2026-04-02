"""Claude API 기반 스킬 품질 분석."""

import json
import logging

import anthropic

from app.core.config import settings
from app.models.quality import AnalyzeRequest, AnalyzeResponse, QualityBreakdown

logger = logging.getLogger(__name__)

QUALITY_ANALYSIS_TOOL = {
    "name": "submit_quality_analysis",
    "description": "스킬 품질 분석 결과를 제출한다.",
    "input_schema": {
        "type": "object",
        "properties": {
            "structure": {
                "type": "number",
                "minimum": 0.0,
                "maximum": 1.0,
                "description": "구조: 컴포넌트 구성, 프롬프트/컨텍스트 분리",
            },
            "clarity": {
                "type": "number",
                "minimum": 0.0,
                "maximum": 1.0,
                "description": "명확성: 지시 명확도, 모호하지 않은 표현",
            },
            "completeness": {
                "type": "number",
                "minimum": 0.0,
                "maximum": 1.0,
                "description": "완성도: 필요 컴포넌트 존재, 엣지 케이스 고려",
            },
            "reusability": {
                "type": "number",
                "minimum": 0.0,
                "maximum": 1.0,
                "description": "재사용성: 파라미터화, 다양한 상황 적용 가능",
            },
            "best_practices": {
                "type": "number",
                "minimum": 0.0,
                "maximum": 1.0,
                "description": "모범 사례: 프롬프트 엔지니어링 베스트 프랙티스 준수",
            },
            "suggestions": {
                "type": "array",
                "items": {"type": "string"},
                "maxItems": 3,
                "description": "개선 제안 (최대 3개, 한국어)",
            },
        },
        "required": ["structure", "clarity", "completeness", "reusability", "best_practices", "suggestions"],
    },
}

SYSTEM_PROMPT = """당신은 AI 스킬/하네스 품질 분석 전문가입니다.
주어진 스킬을 아래 5가지 기준으로 평가하세요.

1. **구조 (structure)**: 컴포넌트가 잘 분리되어 있는가? PROMPT/CONTEXT/TOOL/OUTPUT 구분이 명확한가?
2. **명확성 (clarity)**: 지시가 명확하고 모호하지 않은가? 누가 읽어도 같은 결과를 낼 수 있는가?
3. **완성도 (completeness)**: 필요한 모든 컴포넌트가 있는가? 엣지 케이스를 고려했는가?
4. **재사용성 (reusability)**: 파라미터화되어 다양한 상황에 적용 가능한가?
5. **모범 사례 (best_practices)**: 프롬프트 엔지니어링 베스트 프랙티스를 따르는가?

각 항목을 0.0~1.0으로 평가하고, 최대 3개의 구체적 개선 제안을 한국어로 제공하세요.
반드시 submit_quality_analysis 도구를 사용하여 결과를 제출하세요."""

_anthropic_client: anthropic.AsyncAnthropic | None = None


def _get_anthropic_client() -> anthropic.AsyncAnthropic:
    """Anthropic 클라이언트 싱글턴."""
    global _anthropic_client  # noqa: PLW0603
    if _anthropic_client is None:
        _anthropic_client = anthropic.AsyncAnthropic(api_key=settings.anthropic_api_key)
    return _anthropic_client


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
            max_tokens=1024,
            system=SYSTEM_PROMPT,
            tools=[QUALITY_ANALYSIS_TOOL],
            tool_choice={"type": "tool", "name": "submit_quality_analysis"},
            messages=[{"role": "user", "content": _build_user_message(request)}],
        )

        # tool_use 블록에서 결과 추출
        for block in response.content:
            if block.type == "tool_use" and block.name == "submit_quality_analysis":
                result = block.input
                breakdown = QualityBreakdown(
                    structure=float(result["structure"]),
                    clarity=float(result["clarity"]),
                    completeness=float(result["completeness"]),
                    reusability=float(result["reusability"]),
                    best_practices=float(result["best_practices"]),
                )
                scores = [breakdown.structure, breakdown.clarity, breakdown.completeness,
                          breakdown.reusability, breakdown.best_practices]
                score = sum(scores) / len(scores)
                return AnalyzeResponse(
                    score=round(score, 4),
                    breakdown=breakdown,
                    suggestions=result.get("suggestions", [])[:3],
                )

        logger.warning("Claude 응답에 tool_use 블록이 없습니다. fallback 반환.")
        return FALLBACK_RESPONSE

    except anthropic.APIError:
        logger.exception("Claude API 호출 실패")
        return FALLBACK_RESPONSE
    except (KeyError, ValueError, json.JSONDecodeError):
        logger.exception("Claude 응답 파싱 실패")
        return FALLBACK_RESPONSE
