-- =====================================================
-- V3: 스프링 시큐리티 과정 — 로그인 계정과 메모
-- ⚠️ 비밀번호 칸에는 "암호문(BCrypt 해시)" 만 들어가요. 진짜 비밀번호는 어디에도 저장하지 않아요.
--    BCrypt 결과는 항상 60글자 → VARCHAR(100) 이면 넉넉해요.
-- =====================================================

-- 로그인 계정 (시큐리티 4장)
CREATE TABLE users (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    email      VARCHAR(100) NOT NULL,
    password   VARCHAR(100) NOT NULL,
    name       VARCHAR(50)  NOT NULL,
    role       VARCHAR(20)  NOT NULL DEFAULT 'USER',   -- USER 또는 ADMIN (6장)
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);

-- 메모 (시큐리티 8장): "내 메모는 나만 지울 수 있다" 를 연습해요
CREATE TABLE memos (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    user_id    BIGINT       NOT NULL,
    content    VARCHAR(500) NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_memos_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE INDEX idx_memos_user ON memos (user_id);
