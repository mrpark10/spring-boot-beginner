-- ===== 7장. JOIN — 여러 표를 하나로 합치기 =====

-- [INNER JOIN] 양쪽에 짝이 "있는" 줄만. 책 + 분야 이름
SELECT b.title, c.name AS 분야
FROM books b
INNER JOIN categories c ON b.category_id = c.id;

-- 결과가 14줄! 15번 '분류 없는 책' 은 category_id 가 NULL 이라 짝이 없어서 빠졌어요

-- [LEFT JOIN] 왼쪽 표는 "전부", 오른쪽은 짝이 있으면 붙이고 없으면 NULL
SELECT b.title, c.name AS 분야
FROM books b
LEFT JOIN categories c ON b.category_id = c.id;

-- 대출 기록 + 회원 이름 + 책 제목 (표 3개 JOIN)
SELECT l.id, m.name AS 회원, b.title AS 책, l.loaned_at, l.returned_at
FROM loans l
JOIN members m ON l.member_id = m.id
JOIN books b ON l.book_id = b.id
ORDER BY l.id;

-- ⭐ 지금 연체 중인 사람 (오늘 = 2026-12-01)
SELECT m.name, b.title, l.due_date, DATEDIFF('2026-12-01', l.due_date) AS 연체일수
FROM loans l
JOIN members m ON l.member_id = m.id
JOIN books b ON l.book_id = b.id
WHERE l.returned_at IS NULL AND l.due_date < '2026-12-01'
ORDER BY 연체일수 DESC;

-- [LEFT JOIN + IS NULL] "한 번도 안 빌린 회원" 찾기 — 아주 자주 쓰는 패턴 ⭐
SELECT m.name
FROM members m
LEFT JOIN loans l ON m.id = l.member_id
WHERE l.id IS NULL;

-- 한 번도 대출되지 않은 책
SELECT b.title
FROM books b
LEFT JOIN loans l ON b.id = l.book_id
WHERE l.id IS NULL;

-- [JOIN + GROUP BY] 회원별 대출 횟수 (이름으로). 안 빌린 사람도 0으로 나오게 LEFT JOIN + COUNT(l.id)
SELECT m.name, COUNT(l.id) AS 대출횟수
FROM members m
LEFT JOIN loans l ON m.id = l.member_id
GROUP BY m.id, m.name
ORDER BY 대출횟수 DESC, m.name;

-- 분야별 대출 횟수 — 어떤 분야가 인기일까?
SELECT c.name AS 분야, COUNT(l.id) AS 대출횟수
FROM categories c
LEFT JOIN books b ON b.category_id = c.id
LEFT JOIN loans l ON l.book_id = b.id
GROUP BY c.id, c.name
ORDER BY 대출횟수 DESC;

-- [SELF JOIN] 같은 표끼리: 같은 도시에 사는 회원 짝꿍 (a.id < b.id 로 중복 짝 제거)
SELECT a.name AS 회원1, b.name AS 회원2, a.city
FROM members a
JOIN members b ON a.city = b.city AND a.id < b.id;

-- 😱 ON 을 빼먹으면? 모든 줄 × 모든 줄 (CROSS JOIN) — 7명 × 5분야 = 35줄
SELECT COUNT(*) AS 줄수 FROM members CROSS JOIN categories;
