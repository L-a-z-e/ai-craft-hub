"""AI Craft Hub AI 서비스 엔트리포인트."""

from fastapi import FastAPI

from app.api.health import router as health_router

app = FastAPI(
    title="AI Craft Hub AI Service",
    description="AI 품질 분석, 추천 서비스",
    version="0.1.0",
)

app.include_router(health_router, prefix="/api/v1")
