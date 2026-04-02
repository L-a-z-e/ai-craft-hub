"""애플리케이션 설정."""

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """환경변수 기반 설정."""

    # AI API Keys
    anthropic_api_key: str = ""
    openai_api_key: str = ""

    # 내부 서비스 인증 키 (Spring Boot → ai-service)
    internal_api_key: str = ""

    # Redis
    redis_url: str = "redis://localhost:6379"

    # 캐시 TTL (초)
    quality_cache_ttl_seconds: int = 3600  # 1시간

    # Claude 모델
    claude_model: str = "claude-sonnet-4-20250514"

    # OpenAI 임베딩 모델
    embedding_model: str = "text-embedding-3-small"
    embedding_dimensions: int = 1536

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
    )


settings = Settings()
