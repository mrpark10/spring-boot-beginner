-- ===== 메시지 큐와 Kafka 8장: Outbox 테이블 (kafka 프로필에서만 만들어져요) =====
-- 대출 저장과 "보낼 메시지" 저장을 한 트랜잭션으로 묶기 위한 보관함
CREATE TABLE outbox_events (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    event_id     VARCHAR(36)  NOT NULL UNIQUE,
    topic        VARCHAR(100) NOT NULL,
    message_key  VARCHAR(100) NOT NULL,
    payload      TEXT         NOT NULL,      -- JSON
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    sent_at      TIMESTAMP    NULL           -- 보냈으면 시각, 아직이면 NULL
);
CREATE INDEX idx_outbox_unsent ON outbox_events (sent_at, id);
