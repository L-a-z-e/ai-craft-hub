"""스킬 조합 분석 모델."""

from pydantic import BaseModel, Field


class SkillSummary(BaseModel):
    """분석 대상 스킬 요약."""

    skill_id: str
    title: str
    description: str
    tags: list[str] = Field(default_factory=list)
    content: str | None = None


class CompositionRequest(BaseModel):
    """스킬 조합 분석 요청."""

    skills: list[SkillSummary] = Field(min_length=2, max_length=10)


class CompatibilityPair(BaseModel):
    """스킬 쌍 호환성."""

    skill_a: str = Field(alias="skillA")
    skill_b: str = Field(alias="skillB")
    score: float
    reason: str

    model_config = {"populate_by_name": True}


class CompositionResponse(BaseModel):
    """조합 분석 결과."""

    synergy_score: float = Field(alias="synergyScore")
    compatibility: list[CompatibilityPair]
    suggested_ordering: list[str] = Field(alias="suggestedOrdering")
    usage_tips: list[str] = Field(alias="usageTips")

    model_config = {"populate_by_name": True}
