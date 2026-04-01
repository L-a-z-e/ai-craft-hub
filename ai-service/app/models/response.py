"""표준 API 응답 모델. packages/shared의 타입과 일관된 구조."""

from datetime import UTC, datetime
from typing import Generic, TypeVar

from pydantic import BaseModel, Field

T = TypeVar("T")


class FieldError(BaseModel):
    """필드 단위 유효성 검사 에러 상세."""

    field: str
    message: str
    rejected_value: object | None = Field(default=None, alias="rejectedValue")


class ErrorResponse(BaseModel):
    """표준 에러 응답."""

    code: str
    message: str
    timestamp: str = Field(default_factory=lambda: datetime.now(tz=UTC).isoformat())
    path: str | None = None
    details: list[FieldError] | None = None


class ApiResponse(BaseModel, Generic[T]):
    """표준 API 응답 래퍼."""

    success: bool
    data: T | None = None
    error: ErrorResponse | None = None

    @classmethod
    def ok(cls, data: T) -> "ApiResponse[T]":
        """성공 응답 생성."""
        return cls(success=True, data=data)

    @classmethod
    def fail(cls, error: ErrorResponse) -> "ApiResponse[None]":
        """실패 응답 생성."""
        return ApiResponse[None](success=False, error=error)


class PageResponse(BaseModel, Generic[T]):
    """페이지네이션 응답."""

    items: list[T]
    page: int
    size: int
    total_elements: int = Field(alias="totalElements")
    total_pages: int = Field(alias="totalPages")
