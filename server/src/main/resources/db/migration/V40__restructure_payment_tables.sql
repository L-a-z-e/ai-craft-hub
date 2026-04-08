-- ============================================================
-- V40: payment 도메인 재설계
-- Phase R1 (F15)
--
-- transactions → orders 리네이밍
-- payment_records → payment_orders 리네이밍
-- refunds 신규 테이블
-- 금액 NUMERIC(19,4) + currency 추가
-- purchases.status 추가
-- settlements 금액 타입/컬럼명 변경
-- ============================================================

-- ────────────────────────────────────────────────
-- 1. transactions → orders 리네이밍
-- ────────────────────────────────────────────────
ALTER TABLE transactions RENAME TO orders;

-- order_id 컬럼을 pg_order_id로 리네이밍 (PG 발급 주문번호)
ALTER TABLE orders RENAME COLUMN order_id TO pg_order_id;

-- 금액 타입 변경 + currency 추가
ALTER TABLE orders ALTER COLUMN amount TYPE NUMERIC(19,4);
ALTER TABLE orders ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'KRW';

-- CHECK 업데이트: amount > 0 → amount >= 0 (쿠폰 100% 할인 대비)
ALTER TABLE orders DROP CONSTRAINT IF EXISTS ck_transactions_amount;
ALTER TABLE orders ADD CONSTRAINT ck_orders_amount CHECK (amount >= 0);

-- 인덱스 이름 변경
DROP INDEX IF EXISTS idx_transactions_buyer;
DROP INDEX IF EXISTS idx_transactions_skill;
DROP INDEX IF EXISTS idx_transactions_status;
CREATE INDEX idx_orders_buyer ON orders(buyer_id, created_at DESC);
CREATE INDEX idx_orders_skill ON orders(skill_id);
CREATE INDEX idx_orders_status ON orders(status);

-- PK 제약조건 이름 변경 (PostgreSQL ALTER TABLE RENAME CONSTRAINT)
-- transactions_pkey → orders_pkey 자동 변경됨 (RENAME TABLE 시)

-- ────────────────────────────────────────────────
-- 2. payment_records → payment_orders 리네이밍
-- ────────────────────────────────────────────────
ALTER TABLE payment_records RENAME TO payment_orders;

-- transaction_id → order_id 리네이밍
ALTER TABLE payment_orders RENAME COLUMN transaction_id TO order_id;

-- pg_provider DEFAULT 제거
ALTER TABLE payment_orders ALTER COLUMN pg_provider DROP DEFAULT;

-- 인덱스 이름 변경
DROP INDEX IF EXISTS idx_payment_records_transaction;
CREATE INDEX idx_payment_orders_order ON payment_orders(order_id);

-- ────────────────────────────────────────────────
-- 3. refunds 테이블 신규 생성
-- ────────────────────────────────────────────────
CREATE TABLE refunds (
    id                      BIGSERIAL PRIMARY KEY,
    public_id               UUID NOT NULL DEFAULT gen_random_uuid() UNIQUE,
    order_id                BIGINT NOT NULL,
    amount                  NUMERIC(19,4) NOT NULL,
    currency                VARCHAR(3) NOT NULL DEFAULT 'KRW',
    reason                  VARCHAR(1000),
    status                  VARCHAR(20) NOT NULL DEFAULT 'REQUESTED',
    refunded_at             TIMESTAMPTZ,
    created_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at              TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_refunds_amount CHECK (amount >= 0)
);

CREATE INDEX idx_refunds_order ON refunds(order_id);
CREATE INDEX idx_refunds_status ON refunds(status);

-- ────────────────────────────────────────────────
-- 4. purchases 보강
-- ────────────────────────────────────────────────
-- status 추가 (ACTIVE/REFUNDED)
ALTER TABLE purchases ADD COLUMN status VARCHAR(15) NOT NULL DEFAULT 'ACTIVE';

-- transaction_id → order_id 리네이밍
ALTER TABLE purchases RENAME COLUMN transaction_id TO order_id;

-- ────────────────────────────────────────────────
-- 5. settlements 금액 타입/컬럼명 변경
-- ────────────────────────────────────────────────
-- transaction_id → order_id
ALTER TABLE settlements RENAME COLUMN transaction_id TO order_id;

-- 금액 타입 변경
ALTER TABLE settlements ALTER COLUMN gross_amount TYPE NUMERIC(19,4);
ALTER TABLE settlements ALTER COLUMN fee_amount TYPE NUMERIC(19,4);
ALTER TABLE settlements ALTER COLUMN net_amount TYPE NUMERIC(19,4);

-- 컬럼명 변경: gross_amount → sell_amount
ALTER TABLE settlements RENAME COLUMN gross_amount TO sell_amount;

-- currency 추가
ALTER TABLE settlements ADD COLUMN currency VARCHAR(3) NOT NULL DEFAULT 'KRW';

-- CHECK 업데이트
ALTER TABLE settlements DROP CONSTRAINT IF EXISTS ck_settlements_amounts;
ALTER TABLE settlements ADD CONSTRAINT ck_settlements_amounts CHECK (
    sell_amount >= 0 AND fee_amount >= 0 AND net_amount = sell_amount - fee_amount
);
