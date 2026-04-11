-- F41: subscriptions 테이블에 결제 실패 재시도 필드 추가
-- retry_count: 현재까지 결제 실패 횟수 (0 = 아직 실패 없음)
-- next_retry_at: 다음 재시도 예약 시각 (NULL = 재시도 대기 중이 아님)
ALTER TABLE subscriptions
    ADD COLUMN retry_count     INT         NOT NULL DEFAULT 0,
    ADD COLUMN next_retry_at   TIMESTAMPTZ NULL;

-- next_retry_at 인덱스: 갱신 스케줄러가 재시도 대상을 빠르게 조회하기 위함
CREATE INDEX idx_subscriptions_next_retry_at ON subscriptions (next_retry_at)
    WHERE next_retry_at IS NOT NULL;
