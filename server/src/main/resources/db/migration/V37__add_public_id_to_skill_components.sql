-- skill_components 테이블에 public_id(UUID) 컬럼 추가
-- SkillComponentId가 UUID 기반으로 외부에 노출되므로 public_id가 필요함
ALTER TABLE skill_components ADD COLUMN public_id UUID NOT NULL DEFAULT gen_random_uuid();
CREATE UNIQUE INDEX uq_skill_components_public_id ON skill_components (public_id);
