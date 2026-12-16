-- ===== 4장. INSERT · UPDATE · DELETE — 데이터 바꾸기 =====

-- [INSERT] 새 책 한 권. 칸 이름을 꼭 적어요 (순서가 바뀌어도 안전)
INSERT INTO books (title, author, category_id, price, published_year, stock)
VALUES ('파이썬 첫걸음', '정파이', 2, 18000, 2026, 2);

-- id 는 AUTO_INCREMENT 라서 DB 가 알아서 16번을 줬어요
SELECT id, title FROM books WHERE title = '파이썬 첫걸음';

-- 여러 줄 한 번에
INSERT INTO categories (id, name) VALUES (6, '요리'), (7, '여행');

SELECT * FROM categories;

-- 적지 않은 칸은 DEFAULT 값이 들어가요 (price=0, stock=1)
INSERT INTO books (title, author) VALUES ('제목만 있는 책', '누군가');

SELECT title, price, stock, category_id FROM books WHERE title = '제목만 있는 책';

-- ❌ NOT NULL 칸(title)을 빼먹으면 에러
INSERT INTO books (author) VALUES ('제목 없는 저자');

-- ❌ UNIQUE 칸(email)이 겹치면 에러
INSERT INTO members (name, email, joined_at) VALUES ('가짜철수', 'chulsoo@example.com', '2026-12-01');

-- [UPDATE] 바꾸기. ⚠️ WHERE 가 없으면 "모든 줄" 이 바뀌어요!
-- 먼저 SELECT 로 바뀔 줄을 확인하는 습관 ⭐
SELECT id, title, price FROM books WHERE id = 4;

UPDATE books SET price = 27000 WHERE id = 4;

SELECT id, title, price FROM books WHERE id = 4;

-- 여러 칸 동시에, 계산식으로: IT 책 재고 1권씩 추가
UPDATE books SET stock = stock + 1 WHERE category_id = 2;

SELECT title, stock FROM books WHERE category_id = 2;

-- 반납 처리: 2번 회원의 3번 책 대출에 반납일 기록
UPDATE loans SET returned_at = '2026-12-01' WHERE member_id = 2 AND book_id = 3 AND returned_at IS NULL;

-- [DELETE] 지우기. 역시 WHERE 필수!
DELETE FROM books WHERE title = '제목만 있는 책';

-- ❌ 다른 표(loans)가 가리키고 있는 책은 못 지워요 (외래키가 지켜 줘요, 6장)
DELETE FROM books WHERE id = 1;

-- 조건으로 여러 줄 한 번에 지우기 (아까 넣은 요리·여행 분야)
DELETE FROM categories WHERE id >= 6;

SELECT COUNT(*) AS 남은분야 FROM categories;
