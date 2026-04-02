"""AI 품질 분석 및 임베딩 API."""

import json
import logging

from fastapi import APIRouter, Depends, Header, HTTPException

from app.core.config import settings
from app.core.redis import get_redis
from app.llm.analyzer import analyze_quality
from app.llm.embedder import generate_embedding
from app.models.embedding import EmbedRequest, EmbedResponse
from app.models.quality import AnalyzeRequest, AnalyzeResponse
from app.models.response import ApiResponse

logger = logging.getLogger(__name__)

router = APIRouter(tags=["AI"])


async def _verify_internal_key(x_internal_key: str = Header(default="")) -> None:
    """내부 서비스 키 검증. 키 미설정 시 검증을 건너뛴다."""
    if settings.internal_api_key and x_internal_key != settings.internal_api_key:
        raise HTTPException(status_code=401, detail="Unauthorized")


@router.post("/ai/analyze", response_model=ApiResponse[AnalyzeResponse], dependencies=[Depends(_verify_internal_key)])
async def analyze(request: AnalyzeRequest) -> ApiResponse[AnalyzeResponse]:
    """스킬 품질을 분석한다. Redis 캐시 우선 확인."""
    cache_key = f"skill:quality:{request.skill_id}"

    # 캐시 확인
    try:
        redis = await get_redis()
        cached = await redis.get(cache_key)
        if cached is not None:
            data = json.loads(cached)
            return ApiResponse.ok(AnalyzeResponse(**data))
    except Exception:
        logger.warning("Redis 캐시 조회 실패, 분석을 진행합니다.", exc_info=True)

    # Claude API 분석
    result = await analyze_quality(request)

    # 캐시 저장
    try:
        redis = await get_redis()
        await redis.set(
            cache_key,
            result.model_dump_json(),
            ex=settings.quality_cache_ttl_seconds,
        )
    except Exception:
        logger.warning("Redis 캐시 저장 실패", exc_info=True)

    return ApiResponse.ok(result)


@router.post("/ai/embed", response_model=ApiResponse[EmbedResponse], dependencies=[Depends(_verify_internal_key)])
async def embed(request: EmbedRequest) -> ApiResponse[EmbedResponse]:
    """텍스트 임베딩을 생성한다."""
    if not settings.openai_api_key:
        raise HTTPException(status_code=503, detail="OpenAI API key is not configured")

    if not request.text.strip():
        raise HTTPException(status_code=400, detail="Text must not be empty")

    result = await generate_embedding(request.text)
    return ApiResponse.ok(result)
