-- skill_quality_scores 테이블에 reusability, best_practices, reasoning 컬럼 추가

ALTER TABLE skill_quality_scores ADD COLUMN reusability NUMERIC(5,2);
ALTER TABLE skill_quality_scores ADD COLUMN best_practices NUMERIC(5,2);
ALTER TABLE skill_quality_scores ADD COLUMN reasoning VARCHAR(5000);

COMMENT ON COLUMN skill_quality_scores.reusability IS '재사용성 점수 (0.00~1.00 정규화)';
COMMENT ON COLUMN skill_quality_scores.best_practices IS '모범 사례 점수 (0.00~1.00 정규화)';
COMMENT ON COLUMN skill_quality_scores.reasoning IS 'AI 분석 근거 (점수 산출 이유)';
