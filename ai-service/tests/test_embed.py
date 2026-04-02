"""임베딩 API 테스트."""

from unittest.mock import AsyncMock, patch

import pytest
from httpx import AsyncClient

from app.models.embedding import EmbedResponse


async def test_embed_returns_embedding(client: AsyncClient) -> None:
    """임베딩 요청 시 벡터를 반환한다."""
    mock_response = EmbedResponse(
        embedding=[0.1] * 1536,
        dimensions=1536,
    )
    with (
        patch("app.api.ai.generate_embedding", new_callable=AsyncMock, return_value=mock_response),
        patch("app.core.config.settings.openai_api_key", "test-key"),
    ):
        response = await client.post(
            "/api/v1/ai/embed",
            json={"text": "Test embedding text"},
        )
    assert response.status_code == 200
    data = response.json()
    assert data["success"] is True
    assert data["data"]["dimensions"] == 1536
    assert len(data["data"]["embedding"]) == 1536


async def test_embed_rejects_empty_text(client: AsyncClient) -> None:
    """빈 텍스트 요청 시 400을 반환한다."""
    with patch("app.core.config.settings.openai_api_key", "test-key"):
        response = await client.post(
            "/api/v1/ai/embed",
            json={"text": "   "},
        )
    assert response.status_code == 400


async def test_embed_returns_503_when_no_api_key(client: AsyncClient) -> None:
    """API 키 미설정 시 503을 반환한다."""
    with patch("app.core.config.settings.openai_api_key", ""):
        response = await client.post(
            "/api/v1/ai/embed",
            json={"text": "Test"},
        )
    assert response.status_code == 503
