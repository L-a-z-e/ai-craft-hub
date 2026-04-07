-- 디지털 워터마크 해시 (buyer 추적용)
ALTER TABLE purchases ADD COLUMN watermark_hash VARCHAR(64);

CREATE INDEX idx_purchases_watermark ON purchases(watermark_hash) WHERE watermark_hash IS NOT NULL;
