-- ===== 6장. 관계와 외래키 — 표와 표 연결하기 =====

-- [1:N] 분야(1) ─< 책(N): books.category_id 가 categories.id 를 가리켜요
SELECT b.title, b.category_id, c.name AS 분야
FROM books b, categories c
WHERE b.category_id = c.id AND b.id <= 5;

-- ❌ 외래키(FK)가 지켜 주는 것 ①: 없는 분야(99)로 책을 넣을 수 없어요
INSERT INTO books (title, author, category_id) VALUES ('유령 분야 책', '누구', 99);

-- ❌ 외래키가 지켜 주는 것 ②: 누가 가리키고 있는 분야는 지울 수 없어요
DELETE FROM categories WHERE id = 1;

-- [N:M] 책 ↔ 태그: "한 책에 태그 여러 개, 한 태그에 책 여러 권"
-- 중간에 "연결 표" 를 둬서 1:N 두 개로 풀어요
CREATE TABLE tags (
    id   INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(20) NOT NULL UNIQUE,
    PRIMARY KEY (id)
);

CREATE TABLE book_tags (
    book_id INT NOT NULL,
    tag_id  INT NOT NULL,
    PRIMARY KEY (book_id, tag_id),                               -- 같은 짝은 한 번만 (복합 기본키)
    FOREIGN KEY (book_id) REFERENCES books (id) ON DELETE CASCADE, -- 책이 지워지면 연결도 같이 삭제
    FOREIGN KEY (tag_id)  REFERENCES tags (id)  ON DELETE CASCADE
);

INSERT INTO tags (name) VALUES ('베스트셀러'), ('입문'), ('청소년추천');

INSERT INTO book_tags (book_id, tag_id) VALUES (1, 1), (1, 3), (2, 1), (4, 2), (5, 2), (6, 2), (12, 3);

-- "입문" 태그가 붙은 책
SELECT b.title
FROM books b, book_tags bt, tags t
WHERE b.id = bt.book_id AND bt.tag_id = t.id AND t.name = '입문';

-- ON DELETE CASCADE 확인: 태그 '입문' 을 지우면 연결(book_tags)도 자동으로 사라져요
DELETE FROM tags WHERE name = '입문';

SELECT COUNT(*) AS 남은연결 FROM book_tags;

-- [1:1] 회원 ─ 회원 상세(프로필): 상세 표의 member_id 를 UNIQUE 로 만들면 1:1
CREATE TABLE member_profiles (
    member_id INT NOT NULL,
    intro     VARCHAR(200),
    PRIMARY KEY (member_id),
    FOREIGN KEY (member_id) REFERENCES members (id)
);

INSERT INTO member_profiles VALUES (1, '책 좋아하는 철수예요');

-- ❌ 같은 회원의 프로필을 하나 더? 기본키가 막아요
INSERT INTO member_profiles VALUES (1, '두 번째 프로필');
