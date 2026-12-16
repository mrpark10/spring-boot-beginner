-- =====================================================
-- V1: 도서관 테이블 만들기 (8강 · 9강)
-- Flyway 가 서버를 켤 때 "아직 안 한 파일만" 순서대로 실행해요.
-- ⚠️ 한 번 실행된 파일은 절대 고치지 말고, 바꿀 게 있으면 V3__... 처럼 새 파일을 만드세요.
-- =====================================================

-- 책 (8강)
CREATE TABLE books (
    id     BIGINT       NOT NULL AUTO_INCREMENT,
    title  VARCHAR(200) NOT NULL,
    author VARCHAR(100),
    price  INT          NOT NULL DEFAULT 0,
    stock  INT          NOT NULL DEFAULT 1,
    PRIMARY KEY (id)
);

-- 회원 (9강)
CREATE TABLE members (
    id    BIGINT       NOT NULL AUTO_INCREMENT,
    name  VARCHAR(50)  NOT NULL,
    email VARCHAR(100) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_members_email UNIQUE (email)
);

-- 대출 (9강): 누가(member) 어떤 책(book)을 빌렸나
CREATE TABLE loans (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    member_id   BIGINT NOT NULL,
    book_id     BIGINT NOT NULL,
    loaned_at   DATE   NOT NULL,
    due_date    DATE   NOT NULL,
    returned_at DATE,
    PRIMARY KEY (id),
    CONSTRAINT fk_loans_member FOREIGN KEY (member_id) REFERENCES members (id),
    CONSTRAINT fk_loans_book   FOREIGN KEY (book_id)   REFERENCES books (id)
);

-- "이 회원이 빌린 책" 을 자주 찾으니까 인덱스 (데이터베이스 10장)
CREATE INDEX idx_loans_member ON loans (member_id);
