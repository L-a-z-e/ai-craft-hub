"""Claude API 기반 스킬 조합 분석."""

import json
import logging

import anthropic

from app.core.config import settings
from app.models.composition import (
    CompatibilityPair,
    CompositionRequest,
    CompositionResponse,
)

logger = logging.getLogger(__name__)

COMPOSITION_ANALYSIS_TOOL = {
    "name": "submit_composition_analysis",
    "description": "스킬 조합 분석 결과를 제출한다.",
    "input_schema": {
        "type": "object",
        "properties": {
            "synergy_score": {
                "type": "number",
                "minimum": 0.0,
                "maximum": 1.0,
                "description": "전체 시너지 점수 (0.0~1.0)",
            },
            "compatibility": {
                "type": "array",
                "items": {
                    "type": "object",
                    "properties": {
                        "skill_a": {"type": "string", "description": "스킬 A ID"},
                        "skill_b": {"type": "string", "description": "스킬 B ID"},
                        "score": {"type": "number", "minimum": 0.0, "maximum": 1.0},
                        "reason": {"type": "string", "description": "호환성 이유 (한국어)"},
                    },
                    "required": ["skill_a", "skill_b", "score", "reason"],
                },
                "description": "스킬 쌍별 호환성 분석",
            },
            "suggested_ordering": {
                "type": "array",
                "items": {"type": "string"},
                "description": "추천 실행 순서 (스킬 ID 목록)",
            },
            "usage_tips": {
                "type": "array",
                "items": {"type": "string"},
                "maxItems": 5,
                "description": "활용 팁 (한국어, 최대 5개)",
            },
        },
        "required": ["synergy_score", "compatibility", "suggested_ordering", "usage_tips"],
    },
}

SYSTEM_PROMPT = """당신은 AI 스킬 조합 분석 전문가입니다.
주어진 스킬들을 분석하여 조합의 시너지를 평가하세요.

분석 기준:
1. **시너지 점수**: 스킬들이 함께 사용될 때의 전체적인 시너지 (0.0~1.0)
2. **호환성**: 각 스킬 쌍의 호환성과 이유
3. **추천 순서**: 최적의 실행 순서
4. **활용 팁**: 조합을 효과적으로 활용하는 방법

반드시 submit_composition_analysis 도구를 사용하여 결과를 제출하세요."""

_anthropic_client: anthropic.AsyncAnthropic | None = None


def _get_anthropic_client() -> anthropic.AsyncAnthropic:
    """Anthropic 클라이언트 싱글턴."""
    global _anthropic_client  # noqa: PLW0603
    if _anthropic_client is None:
        _anthropic_client = anthropic.AsyncAnthropic(api_key=settings.anthropic_api_key)
    return _anthropic_client


FALLBACK_RESPONSE = CompositionResponse(
    synergy_score=0.5,
    compatibility=[],
    suggested_ordering=[],
    usage_tips=["AI 분석 서비스가 일시적으로 불가합니다. 나중에 다시 시도해주세요."],
)


def _build_user_message(request: CompositionRequest) -> str:
    """분석 대상 스킬 목록을 사용자 메시지로 변환한다."""
    parts = ["# 분석 대상 스킬 목록\n"]
    for i, skill in enumerate(request.skills, 1):
        parts.append(f"## 스킬 {i}: {skill.title} (ID: {skill.skill_id})")
        parts.append(f"설명: {skill.description}")
        if skill.tags:
            parts.append(f"태그: {', '.join(skill.tags)}")
        if skill.content:
            parts.append(f"내용:\n{skill.content[:1000]}")
        parts.append("")
    return "\n".join(parts)


async def analyze_composition(request: CompositionRequest) -> CompositionResponse:
    """Claude API로 스킬 조합을 분석한다. 실패 시 fallback 반환."""
    if not settings.anthropic_api_key:
        logger.warning("ANTHROPIC_API_KEY가 설정되지 않았습니다. fallback을 반환합니다.")
        return FALLBACK_RESPONSE

    try:
        client = _get_anthropic_client()
        response = await client.messages.create(  # type: ignore[call-overload]
            model=settings.claude_model,
            max_tokens=2048,
            system=SYSTEM_PROMPT,
            tools=[COMPOSITION_ANALYSIS_TOOL],
            tool_choice={"type": "tool", "name": "submit_composition_analysis"},
            messages=[{"role": "user", "content": _build_user_message(request)}],
        )

        for block in response.content:
            if block.type == "tool_use" and block.name == "submit_composition_analysis":
                result = block.input
                return CompositionResponse(
                    synergy_score=float(result["synergy_score"]),
                    compatibility=[
                        CompatibilityPair(
                            skill_a=pair["skill_a"],
                            skill_b=pair["skill_b"],
                            score=float(pair["score"]),
                            reason=pair["reason"],
                        )
                        for pair in result.get("compatibility", [])
                    ],
                    suggested_ordering=result.get("suggested_ordering", []),
                    usage_tips=result.get("usage_tips", [])[:5],
                )

        logger.warning("Claude 응답에 tool_use 블록이 없습니다. fallback 반환.")
        return FALLBACK_RESPONSE

    except anthropic.APIError:
        logger.exception("Claude API 호출 실패")
        return FALLBACK_RESPONSE
    except (KeyError, ValueError, json.JSONDecodeError):
        logger.exception("Claude 응답 파싱 실패")
        return FALLBACK_RESPONSE
