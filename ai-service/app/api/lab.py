"""Lab API — 스킬 조합 분석 + 워터마크."""

import hashlib
import json
import logging

from fastapi import APIRouter, Depends, Header, HTTPException

from app.core.config import settings
from app.core.redis import get_redis
from app.llm.composer import analyze_composition
from app.llm.watermarker import extract_watermark, insert_watermark
from app.models.composition import CompositionRequest, CompositionResponse
from app.models.response import ApiResponse
from app.models.watermark import (
    WatermarkExtractRequest,
    WatermarkExtractResponse,
    WatermarkInsertRequest,
    WatermarkInsertResponse,
)

logger = logging.getLogger(__name__)

router = APIRouter(tags=["Lab"])


async def _verify_internal_key(x_internal_key: str = Header(default="")) -> None:
    """내부 서비스 키 검증."""
    if settings.internal_api_key and x_internal_key != settings.internal_api_key:
        raise HTTPException(status_code=401, detail="Unauthorized")


@router.post(
    "/ai/compose",
    response_model=ApiResponse[CompositionResponse],
    dependencies=[Depends(_verify_internal_key)],
)
async def compose(request: CompositionRequest) -> ApiResponse[CompositionResponse]:
    """스킬 조합 시너지를 분석한다. Redis 캐시 우선 확인."""
    # 캐시 키: 정렬된 스킬 ID의 해시
    sorted_ids = sorted(s.skill_id for s in request.skills)
    cache_key = f"lab:composition:{hashlib.sha256(':'.join(sorted_ids).encode()).hexdigest()[:16]}"

    try:
        redis = await get_redis()
        cached = await redis.get(cache_key)
        if cached is not None:
            data = json.loads(cached)
            return ApiResponse.ok(CompositionResponse(**data))
    except Exception:
        logger.warning("Redis 캐시 조회 실패, 분석을 진행합니다.", exc_info=True)

    result = await analyze_composition(request)

    try:
        redis = await get_redis()
        await redis.set(cache_key, result.model_dump_json(by_alias=True), ex=3600)
    except Exception:
        logger.warning("Redis 캐시 저장 실패", exc_info=True)

    return ApiResponse.ok(result)


@router.post(
    "/ai/watermark/insert",
    response_model=ApiResponse[WatermarkInsertResponse],
    dependencies=[Depends(_verify_internal_key)],
)
async def watermark_insert(request: WatermarkInsertRequest) -> ApiResponse[WatermarkInsertResponse]:
    """콘텐츠에 워터마크를 삽입한다."""
    watermarked_content, watermark_hash = insert_watermark(request.content, request.buyer_id)
    return ApiResponse.ok(
        WatermarkInsertResponse(
            watermarked_content=watermarked_content,
            watermark_hash=watermark_hash,
        )
    )


@router.post(
    "/ai/watermark/extract",
    response_model=ApiResponse[WatermarkExtractResponse],
    dependencies=[Depends(_verify_internal_key)],
)
async def watermark_extract(request: WatermarkExtractRequest) -> ApiResponse[WatermarkExtractResponse]:
    """콘텐츠에서 워터마크를 추출한다."""
    buyer_id, watermark_hash, confidence = extract_watermark(request.content)
    return ApiResponse.ok(
        WatermarkExtractResponse(
            found=buyer_id is not None,
            buyer_id=buyer_id,
            watermark_hash=watermark_hash,
            confidence=confidence,
        )
    )
