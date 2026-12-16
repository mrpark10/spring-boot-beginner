-- =====================================================
-- 데이터베이스 과정 연습용 "구즉 도서관" 테이블
-- SqlPlayground 가 장마다 이 파일 → library-data.sql → chXX 파일 순서로 실행해요.
-- (매번 새로 만들어서, 연습하다 데이터를 망가뜨려도 괜찮아요)
-- =====================================================

-- 분야 (소설, IT ...)
CREATE TABLE categories (
    id   INT         NOT NULL,
    name VARCHAR(30) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (name)
);

-- 책
CREATE TABLE books (
    id             INT          NOT NULL AUTO_INCREMENT,
    title          VARCHAR(200) NOT NULL,
    author         VARCHAR(100) NOT NULL,
    category_id    INT,
    price          INT          NOT NULL DEFAULT 0,
    published_year INT,
    stock          INT          NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    FOREIGN KEY (category_id) REFERENCES categories (id)
);

-- 회원
CREATE TABLE members (
    id         INT          NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50)  NOT NULL,
    email      VARCHAR(100) NOT NULL,
    grade      VARCHAR(10)  NOT NULL DEFAULT 'BASIC',
    birth_year INT,
    city       VARCHAR(20),
    joined_at  DATE         NOT NULL,
    PRIMARY KEY (id),
    UNIQUE (email)
);

-- 대출: 누가(member_id) 어떤 책(book_id)을 언제 빌리고 언제 돌려줬나
CREATE TABLE loans (
    id          INT  NOT NULL AUTO_INCREMENT,
    member_id   INT  NOT NULL,
    book_id     INT  NOT NULL,
    loaned_at   DATE NOT NULL,
    due_date    DATE NOT NULL,
    returned_at DATE,
    PRIMARY KEY (id),
    FOREIGN KEY (member_id) REFERENCES members (id),
    FOREIGN KEY (book_id)   REFERENCES books (id)
);
