"""품질 분석 요청/응답 모델."""

from pydantic import BaseModel, Field


class ComponentData(BaseModel):
    """스킬 컴포넌트 데이터."""

    type: str = Field(description="컴포넌트 유형 (PROMPT, CONTEXT, TOOL, OUTPUT)")
    content: str = Field(description="컴포넌트 내용")


class AnalyzeRequest(BaseModel):
    """품질 분석 요청."""

    skill_id: str = Field(description="스킬 ID")
    title: str = Field(description="스킬 제목")
    description: str = Field(description="스킬 설명")
    components: list[ComponentData] = Field(default_factory=list, description="컴포넌트 목록")
    tags: list[str] = Field(default_factory=list, description="태그 목록")


class RawQualityBreakdown(BaseModel):
    """Claude API에서 직접 받는 정수 점수 (1~5)."""

    structure: int = Field(ge=1, le=5, description="구조 점수 (1~5)")
    clarity: int = Field(ge=1, le=5, description="명확성 점수 (1~5)")
    completeness: int = Field(ge=1, le=5, description="완성도 점수 (1~5)")
    reusability: int = Field(ge=1, le=5, description="재사용성 점수 (1~5)")
    best_practices: int = Field(ge=1, le=5, description="모범 사례 점수 (1~5)")


class QualityBreakdown(BaseModel):
    """정규화된 0.0~1.0 품질 점수 세부 항목."""

    structure: float = Field(ge=0.0, le=1.0, description="구조 점수")
    clarity: float = Field(ge=0.0, le=1.0, description="명확성 점수")
    completeness: float = Field(ge=0.0, le=1.0, description="완성도 점수")
    reusability: float = Field(ge=0.0, le=1.0, description="재사용성 점수")
    best_practices: float = Field(ge=0.0, le=1.0, description="모범 사례 점수")


class AnalyzeResponse(BaseModel):
    """품질 분석 응답."""

    score: float = Field(ge=0.0, le=1.0, description="전체 점수")
    breakdown: QualityBreakdown = Field(description="항목별 점수")
    suggestions: list[str] = Field(default_factory=list, description="개선 제안 (최대 3개)")
    reasoning: str = Field(default="", description="각 기준별 평가 근거")
