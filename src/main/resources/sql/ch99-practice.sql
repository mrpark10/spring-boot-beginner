-- ===== 99. 종합 실습 정답 — 구즉 도서관 운영 리포트 =====
-- 문제는 데이터베이스/99-종합실습.md 에 있어요. 먼저 직접 풀어 보고 비교하세요!
-- (오늘 = 2026-12-01)

-- Q1. 2020년 이후 나온 책을 최신순으로
SELECT title, published_year FROM books WHERE published_year >= 2020 ORDER BY published_year DESC, title;

-- Q2. 성이 '김' 인 회원
SELECT name, email FROM members WHERE name LIKE '김%';

-- Q3. 15,000원 ~ 25,000원 책은 몇 권?
SELECT COUNT(*) AS 책수 FROM books WHERE price BETWEEN 15000 AND 25000;

-- Q4. 분야별 책 수 (분야 없는 책은 '미분류')
SELECT COALESCE(c.name, '미분류') AS 분야, COUNT(*) AS 책수
FROM books b
LEFT JOIN categories c ON b.category_id = c.id
GROUP BY c.name
ORDER BY 책수 DESC;

-- Q5. 지금 대출 중인 책과 빌린 사람
SELECT b.title, m.name, l.due_date
FROM loans l
JOIN books b ON l.book_id = b.id
JOIN members m ON l.member_id = m.id
WHERE l.returned_at IS NULL
ORDER BY l.due_date;

-- Q6. 연체 목록 (연체일수 많은 순)
SELECT m.name, b.title, DATEDIFF('2026-12-01', l.due_date) AS 연체일수
FROM loans l
JOIN books b ON l.book_id = b.id
JOIN members m ON l.member_id = m.id
WHERE l.returned_at IS NULL AND l.due_date < '2026-12-01'
ORDER BY 연체일수 DESC;

-- Q7. 한 번도 안 빌려 간 책
SELECT b.title FROM books b LEFT JOIN loans l ON b.id = l.book_id WHERE l.id IS NULL ORDER BY b.id;

-- Q8. 대출왕 TOP 3
SELECT m.name, COUNT(*) AS 대출횟수
FROM loans l JOIN members m ON l.member_id = m.id
GROUP BY m.id, m.name
ORDER BY 대출횟수 DESC, m.name
LIMIT 3;

-- Q9. 늦게 반납한 적이 있는 회원 (중복 없이)
SELECT DISTINCT m.name
FROM loans l JOIN members m ON l.member_id = m.id
WHERE l.returned_at > l.due_date;

-- Q10. 도시별 회원 수와 평균 출생년도 (도시 미입력 제외)
SELECT city, COUNT(*) AS 회원수, AVG(birth_year) AS 평균출생년도
FROM members WHERE city IS NOT NULL
GROUP BY city ORDER BY 회원수 DESC;

-- Q11. 2026년 월별 대출 건수
SELECT MONTH(loaned_at) AS 월, COUNT(*) AS 대출건수
FROM loans WHERE YEAR(loaned_at) = 2026
GROUP BY MONTH(loaned_at) ORDER BY 월;

-- Q12. IT 책 중 "IT 평균 가격" 보다 비싼 책
SELECT title, price FROM books
WHERE category_id = 2 AND price > (SELECT AVG(price) FROM books WHERE category_id = 2);

-- Q13. VIP 회원이 빌린 적 있는 책 (중복 없이)
SELECT DISTINCT b.title
FROM loans l
JOIN members m ON l.member_id = m.id
JOIN books b ON l.book_id = b.id
WHERE m.grade = 'VIP'
ORDER BY b.title;

-- Q14. 분야별 가장 비싼 책
SELECT c.name AS 분야, t.title, t.price FROM (
    SELECT category_id, title, price,
           ROW_NUMBER() OVER (PARTITION BY category_id ORDER BY price DESC) AS rn
    FROM books WHERE category_id IS NOT NULL
) t JOIN categories c ON t.category_id = c.id
WHERE t.rn = 1 ORDER BY t.price DESC;

-- Q15. 회원별 "지금 빌리고 있는" 권수 (0권도 표시)
SELECT m.name, COUNT(l.id) AS 대출중
FROM members m
LEFT JOIN loans l ON l.member_id = m.id AND l.returned_at IS NULL
GROUP BY m.id, m.name
ORDER BY 대출중 DESC, m.name;

-- Q16. 반납된 대출의 평균 대출 일수
SELECT AVG(DATEDIFF(returned_at, loaned_at)) AS 평균대출일수 FROM loans WHERE returned_at IS NOT NULL;

-- Q17. 지금 연체 중인 회원의 등급을 'WARN' 으로
UPDATE members SET grade = 'WARN'
WHERE id IN (SELECT member_id FROM loans WHERE returned_at IS NULL AND due_date < '2026-12-01');

SELECT name, grade FROM members ORDER BY id;

-- Q18. 신입 회원 가입 + 첫 대출을 한 트랜잭션으로
SET AUTOCOMMIT FALSE;

INSERT INTO members (name, email, joined_at) VALUES ('한가람', 'garam@example.com', '2026-12-01');

UPDATE books SET stock = stock - 1 WHERE id = 2 AND stock > 0;

INSERT INTO loans (member_id, book_id, loaned_at, due_date)
VALUES ((SELECT id FROM members WHERE email = 'garam@example.com'), 2, '2026-12-01', '2026-12-15');

COMMIT;

SET AUTOCOMMIT TRUE;

SELECT m.name, b.title, b.stock AS 남은재고
FROM loans l JOIN members m ON l.member_id = m.id JOIN books b ON l.book_id = b.id
WHERE m.email = 'garam@example.com';

-- Q19. 회원 통계 뷰
CREATE VIEW member_stats AS
SELECT m.name,
       COUNT(l.id) AS 총대출,
       SUM(CASE WHEN l.id IS NOT NULL AND l.returned_at IS NULL THEN 1 ELSE 0 END) AS 대출중,
       SUM(CASE WHEN l.returned_at IS NULL AND l.due_date < '2026-12-01' THEN 1 ELSE 0 END) AS 연체중
FROM members m
LEFT JOIN loans l ON l.member_id = m.id
GROUP BY m.id, m.name;

SELECT * FROM member_stats ORDER BY 총대출 DESC;

-- Q20. "이 책 누가 빌렸지?" 는 빠를까? (외래키 칸에는 인덱스가 자동으로 생겨요)
EXPLAIN SELECT * FROM loans WHERE book_id = 4;
