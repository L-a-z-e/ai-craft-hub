"""OpenAI 임베딩 생성."""

import logging

import openai

from app.core.config import settings
from app.models.embedding import EmbedResponse

logger = logging.getLogger(__name__)

_openai_client: openai.AsyncOpenAI | None = None


def _get_openai_client() -> openai.AsyncOpenAI:
    """OpenAI 클라이언트 싱글턴."""
    global _openai_client  # noqa: PLW0603
    if _openai_client is None:
        _openai_client = openai.AsyncOpenAI(api_key=settings.openai_api_key)
    return _openai_client


async def generate_embedding(text: str) -> EmbedResponse:
    """OpenAI API로 텍스트 임베딩을 생성한다."""
    client = _get_openai_client()

    response = await client.embeddings.create(
        model=settings.embedding_model,
        input=text[:6000],  # 한국어 1글자 ≒ 1~2토큰, 8191토큰 한계 대비 보수적 절단
        dimensions=settings.embedding_dimensions,
    )

    embedding = response.data[0].embedding
    return EmbedResponse(
        embedding=embedding,
        dimensions=len(embedding),
    )
