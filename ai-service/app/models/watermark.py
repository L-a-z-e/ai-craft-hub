"""워터마크 모델."""

from pydantic import BaseModel, Field


class WatermarkInsertRequest(BaseModel):
    """워터마크 삽입 요청."""

    content: str
    buyer_id: str


class WatermarkInsertResponse(BaseModel):
    """워터마크 삽입 결과."""

    watermarked_content: str = Field(alias="watermarkedContent")
    watermark_hash: str = Field(alias="watermarkHash")

    model_config = {"populate_by_name": True}


class WatermarkExtractRequest(BaseModel):
    """워터마크 추출 요청."""

    content: str


class WatermarkExtractResponse(BaseModel):
    """워터마크 추출 결과."""

    found: bool
    buyer_id: str | None = Field(default=None, alias="buyerId")
    watermark_hash: str | None = Field(default=None, alias="watermarkHash")
    confidence: float

    model_config = {"populate_by_name": True}
