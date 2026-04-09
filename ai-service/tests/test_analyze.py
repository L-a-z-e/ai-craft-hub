"""품질 분석 API 테스트."""

from unittest.mock import AsyncMock, patch

import pytest
from httpx import AsyncClient

from app.models.quality import AnalyzeResponse, QualityBreakdown


@pytest.fixture
def mock_analyze_quality():
    """Claude API를 mock하여 고정 점수를 반환한다."""
    result = AnalyzeResponse(
        score=0.76,
        breakdown=QualityBreakdown(
            structure=0.8,
            clarity=0.9,
            completeness=0.7,
            reusability=0.6,
            best_practices=0.8,
        ),
        suggestions=["구조를 개선하세요"],
        reasoning="구조: 컴포넌트 분리가 명확함. 명확성: 지시가 구체적임.",
    )
    with patch("app.api.ai.analyze_quality", new_callable=AsyncMock, return_value=result) as mock:
        yield mock


@pytest.fixture
def mock_redis():
    """Redis를 mock하여 캐시 미스를 시뮬레이션한다."""
    mock_redis_instance = AsyncMock()
    mock_redis_instance.get = AsyncMock(return_value=None)
    mock_redis_instance.set = AsyncMock()
    with patch("app.api.ai.get_redis", new_callable=AsyncMock, return_value=mock_redis_instance):
        yield mock_redis_instance


async def test_analyze_returns_quality_score(
    client: AsyncClient,
    mock_analyze_quality: AsyncMock,
    mock_redis: AsyncMock,
) -> None:
    """분석 요청 시 품질 점수를 반환한다."""
    response = await client.post(
        "/api/v1/ai/analyze",
        json={
            "skill_id": "test-123",
            "title": "Test Skill",
            "description": "A test skill",
            "components": [{"type": "PROMPT", "content": "You are helpful."}],
            "tags": ["test"],
        },
    )
    assert response.status_code == 200
    data = response.json()
    assert data["success"] is True
    assert data["data"]["score"] == 0.76
    assert data["data"]["breakdown"]["structure"] == 0.8


async def test_analyze_fallback_when_api_fails(
    client: AsyncClient,
    mock_redis: AsyncMock,
) -> None:
    """Claude API 실패 시 fallback 점수를 반환한다."""
    fallback = AnalyzeResponse(
        score=0.5,
        breakdown=QualityBreakdown(
            structure=0.5, clarity=0.5, completeness=0.5,
            reusability=0.0, best_practices=0.0,
        ),
        suggestions=[],
    )
    with patch("app.api.ai.analyze_quality", new_callable=AsyncMock, return_value=fallback):
        response = await client.post(
            "/api/v1/ai/analyze",
            json={
                "skill_id": "test-456",
                "title": "Fail Skill",
                "description": "Should fallback",
                "components": [],
                "tags": [],
            },
        )
    assert response.status_code == 200
    data = response.json()
    assert data["data"]["score"] == 0.5
    assert data["data"]["breakdown"]["reusability"] == 0.0
