"""AI Craft Hub AI 서비스 엔트리포인트."""

from collections.abc import AsyncIterator
from contextlib import asynccontextmanager

from fastapi import FastAPI

from app.api.ai import router as ai_router
from app.api.health import router as health_router
from app.api.lab import router as lab_router
from app.core.redis import close_redis


@asynccontextmanager
async def lifespan(_app: FastAPI) -> AsyncIterator[None]:
    """애플리케이션 라이프사이클 관리."""
    yield
    await close_redis()


app = FastAPI(
    title="AI Craft Hub AI Service",
    description="AI 품질 분석, 추천 서비스",
    version="0.1.0",
    lifespan=lifespan,
)

app.include_router(health_router, prefix="/api/v1")
app.include_router(ai_router, prefix="/api/v1")
app.include_router(lab_router, prefix="/api/v1")
