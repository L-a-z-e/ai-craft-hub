"""스킬 조합 분석 API 테스트."""

from unittest.mock import AsyncMock, patch

import pytest
from httpx import AsyncClient

from app.models.composition import CompatibilityPair, CompositionResponse


@pytest.fixture
def mock_compose():
    """analyze_composition mock."""
    response = CompositionResponse(
        synergy_score=0.85,
        compatibility=[
            CompatibilityPair(skill_a="s1", skill_b="s2", score=0.9, reason="Good match"),
        ],
        suggested_ordering=["s1", "s2"],
        usage_tips=["Use s1 before s2"],
    )
    with patch("app.api.lab.analyze_composition", new_callable=AsyncMock, return_value=response) as m:
        yield m


@pytest.fixture
def mock_redis():
    """Redis mock (캐시 미스)."""
    redis_mock = AsyncMock()
    redis_mock.get = AsyncMock(return_value=None)
    redis_mock.set = AsyncMock(return_value=True)
    with patch("app.api.lab.get_redis", new_callable=AsyncMock, return_value=redis_mock):
        yield redis_mock


def _make_skills(count: int = 2) -> list[dict]:
    return [
        {"skill_id": f"skill-{i}", "title": f"Skill {i}", "description": f"Desc {i}"}
        for i in range(count)
    ]


async def test_compose_success(client: AsyncClient, mock_compose, mock_redis) -> None:
    """정상 분석 요청."""
    resp = await client.post(
        "/api/v1/ai/compose",
        json={"skills": _make_skills(3)},
    )
    assert resp.status_code == 200
    body = resp.json()
    assert body["success"] is True
    assert body["data"]["synergyScore"] == 0.85
    assert len(body["data"]["compatibility"]) == 1


async def test_compose_min_skills(client: AsyncClient) -> None:
    """최소 2개 미만 → 422."""
    resp = await client.post(
        "/api/v1/ai/compose",
        json={"skills": _make_skills(1)},
    )
    assert resp.status_code == 422


async def test_compose_max_skills(client: AsyncClient) -> None:
    """최대 10개 초과 → 422."""
    resp = await client.post(
        "/api/v1/ai/compose",
        json={"skills": _make_skills(11)},
    )
    assert resp.status_code == 422


async def test_compose_fallback_on_api_failure(client: AsyncClient, mock_redis) -> None:
    """Claude API 실패 시 fallback."""
    with patch("app.api.lab.analyze_composition", new_callable=AsyncMock) as mock_fn:
        # FALLBACK_RESPONSE 반환
        from app.llm.composer import FALLBACK_RESPONSE

        mock_fn.return_value = FALLBACK_RESPONSE
        resp = await client.post(
            "/api/v1/ai/compose",
            json={"skills": _make_skills(2)},
        )
    assert resp.status_code == 200
    data = resp.json()["data"]
    assert data["synergyScore"] == 0.5  # fallback 기본값
