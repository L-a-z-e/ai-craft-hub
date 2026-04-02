"""임베딩 요청/응답 모델."""

from pydantic import BaseModel, Field


class EmbedRequest(BaseModel):
    """임베딩 생성 요청."""

    text: str = Field(description="임베딩할 텍스트")


class EmbedResponse(BaseModel):
    """임베딩 생성 응답."""

    embedding: list[float] = Field(description="임베딩 벡터")
    dimensions: int = Field(description="벡터 차원 수")
