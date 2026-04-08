-- experiment_variants 테이블에 외부 식별자(public_id) 컬럼 추가
-- VariantId(UUID) ↔ experiment_variants.id(Long BIGSERIAL) 매핑에 사용
ALTER TABLE experiment_variants
    ADD COLUMN public_id UUID NOT NULL DEFAULT gen_random_uuid();

CREATE UNIQUE INDEX uq_experiment_variants_public_id ON experiment_variants (public_id);
