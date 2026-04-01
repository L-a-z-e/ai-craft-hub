"""헬스체크 엔드포인트."""

from datetime import UTC, datetime

from fastapi import APIRouter

from app.models.response import ApiResponse

router = APIRouter()


@router.get("/health")
async def health() -> ApiResponse[dict[str, str]]:
    """애플리케이션 레벨 헬스체크."""
    return ApiResponse(
        success=True,
        data={
            "status": "UP",
            "timestamp": datetime.now(tz=UTC).isoformat(),
        },
    )
