-- ===== 5장. 테이블 만들기 — 자료형과 제약조건 =====

-- 도서관에 "열람실 좌석 예약" 기능을 만든다고 해 봐요.
CREATE TABLE seats (
    id          INT          NOT NULL AUTO_INCREMENT,  -- 번호: 자동 증가
    seat_no     VARCHAR(10)  NOT NULL,                 -- 좌석 이름 "A-01"
    floor       TINYINT      NOT NULL DEFAULT 1,       -- 층 (작은 정수)
    has_outlet  BOOLEAN      NOT NULL DEFAULT FALSE,   -- 콘센트 있나
    hourly_fee  DECIMAL(6,0) NOT NULL DEFAULT 0,       -- 돈은 DECIMAL (정확한 숫자)
    note        TEXT,                                  -- 긴 글 (NULL 가능)
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    UNIQUE (seat_no),                                  -- 좌석 이름은 겹치면 안 됨
    CHECK (floor BETWEEN 1 AND 5)                      -- 1~5층만
);

INSERT INTO seats (seat_no, floor, has_outlet) VALUES ('A-01', 1, TRUE), ('A-02', 1, FALSE), ('B-01', 2, TRUE);

SELECT id, seat_no, floor, has_outlet, hourly_fee, note FROM seats;

-- ❌ CHECK 위반 (9층은 없어요)
INSERT INTO seats (seat_no, floor) VALUES ('Z-99', 9);

-- ❌ UNIQUE 위반
INSERT INTO seats (seat_no) VALUES ('A-01');

-- [ALTER] 이미 있는 표 고치기: 칸 추가
ALTER TABLE seats ADD COLUMN is_quiet BOOLEAN NOT NULL DEFAULT TRUE;

SELECT seat_no, is_quiet FROM seats;

-- 칸 이름 바꾸기
ALTER TABLE seats RENAME COLUMN note TO memo;

SHOW COLUMNS FROM seats;

-- [TRUNCATE] 내용만 싹 비우기 (표는 남아요)
TRUNCATE TABLE seats;

SELECT COUNT(*) FROM seats;

-- [DROP] 표 자체를 없애기 ⚠️ 되돌릴 수 없어요
DROP TABLE seats;

-- ❌ 이제 seats 는 없으니 에러
SELECT * FROM seats;
