-- ===== 8장. 서브쿼리 · 뷰 · UNION · 윈도 함수 =====

-- [서브쿼리] 쿼리 안의 쿼리. "평균 가격보다 비싼 책"
SELECT title, price FROM books
WHERE price > (SELECT AVG(price) FROM books)
ORDER BY price DESC;

-- IN + 서브쿼리: 지금 대출 중인 책 목록
SELECT title FROM books
WHERE id IN (SELECT book_id FROM loans WHERE returned_at IS NULL);

-- EXISTS: "하나라도 있으면" — VIP 중에 연체 중인 사람이 있나?
SELECT m.name FROM members m
WHERE m.grade = 'VIP'
  AND EXISTS (SELECT 1 FROM loans l
              WHERE l.member_id = m.id AND l.returned_at IS NULL AND l.due_date < '2026-12-01');

-- FROM 절 서브쿼리 (인라인 뷰): 회원별 대출 수를 먼저 구하고, 그 평균
SELECT AVG(cnt) AS 회원당평균대출
FROM (SELECT member_id, COUNT(*) AS cnt FROM loans GROUP BY member_id) t;

-- SELECT 절 서브쿼리: 책마다 몇 번 빌려졌나
SELECT title, (SELECT COUNT(*) FROM loans l WHERE l.book_id = b.id) AS 대출횟수
FROM books b
ORDER BY 대출횟수 DESC
LIMIT 5;

-- [VIEW] 자주 쓰는 복잡한 쿼리에 이름 붙이기 (가상의 표)
CREATE VIEW overdue_loans AS
SELECT m.name AS member_name, b.title AS book_title, l.due_date
FROM loans l
JOIN members m ON l.member_id = m.id
JOIN books b ON l.book_id = b.id
WHERE l.returned_at IS NULL AND l.due_date < '2026-12-01';

-- 이제 표처럼 간단히!
SELECT * FROM overdue_loans ORDER BY due_date;

-- [UNION] 위아래로 합치기 (칸 개수·종류가 같아야 해요). UNION 은 중복 제거, UNION ALL 은 그대로
SELECT name, '회원' AS 구분 FROM members WHERE city = '세종'
UNION ALL
SELECT author, '저자' FROM books WHERE category_id = 4;

-- [윈도 함수] 묶되, 줄은 그대로 두고 옆에 계산값 붙이기
-- ROW_NUMBER: 분야별로 가격 순위 매기기
SELECT category_id, title, price,
       ROW_NUMBER() OVER (PARTITION BY category_id ORDER BY price DESC) AS 분야내순위
FROM books
WHERE category_id IS NOT NULL
ORDER BY category_id, 분야내순위;

-- RANK vs DENSE_RANK: 동점 처리 차이 (5000원 만화 두 권!)
SELECT title, price,
       RANK()       OVER (ORDER BY price) AS rank_순위,
       DENSE_RANK() OVER (ORDER BY price) AS dense_순위
FROM books
WHERE price <= 14000;

-- "분야별 가장 비싼 책 1권씩" — 윈도 함수 + 서브쿼리 조합 ⭐
SELECT category_id, title, price FROM (
    SELECT category_id, title, price,
           ROW_NUMBER() OVER (PARTITION BY category_id ORDER BY price DESC) AS rn
    FROM books WHERE category_id IS NOT NULL
) t
WHERE rn = 1
ORDER BY category_id;
