-- ===== 3장. 함수와 집계 — 세고, 더하고, 묶기 =====

-- [문자 함수] CONCAT 붙이기, CHAR_LENGTH 글자 수, SUBSTRING 자르기, UPPER 대문자
SELECT CONCAT(title, ' (', author, ')') AS 책, CHAR_LENGTH(title) AS 글자수 FROM books LIMIT 5;

SELECT email, SUBSTRING(email, 1, 5) AS 앞5글자, UPPER(email) AS 대문자 FROM members LIMIT 3;

SELECT REPLACE(email, '@example.com', '') AS 아이디 FROM members;

-- [숫자 함수] ROUND 반올림, FLOOR 내림, MOD 나머지
SELECT ROUND(13800 * 0.9, -2) AS 백원반올림, FLOOR(13800 / 1000) AS 천원단위, MOD(17, 5) AS 나머지;

-- [날짜 함수] YEAR/MONTH 꺼내기, DATEDIFF(끝, 시작) 며칠 차이
SELECT name, joined_at, YEAR(joined_at) AS 가입년도, MONTH(joined_at) AS 가입월 FROM members;

SELECT id, loaned_at, returned_at, DATEDIFF(returned_at, loaned_at) AS 빌린일수
FROM loans WHERE returned_at IS NOT NULL;

-- [NULL 처리] COALESCE(값, 대신할값): NULL 이면 대신할 값으로
SELECT name, COALESCE(city, '미입력') AS 도시 FROM members;

-- [CASE] 조건에 따라 다른 값 — 자바의 if/switch 같은 것
SELECT title, price,
       CASE
           WHEN price >= 25000 THEN '비쌈'
           WHEN price >= 15000 THEN '보통'
           ELSE '저렴'
       END AS 가격대
FROM books;

-- ===== 집계 함수: 여러 줄 → 한 줄 =====
-- COUNT 개수, SUM 합계, AVG 평균, MIN 최소, MAX 최대
SELECT COUNT(*) AS 책수, SUM(stock) AS 총재고, AVG(price) AS 평균가, MIN(price) AS 최저가, MAX(price) AS 최고가
FROM books;

-- COUNT(*) 는 모든 줄, COUNT(칸) 은 NULL 이 아닌 줄만 세요!
SELECT COUNT(*) AS 전체회원, COUNT(city) AS 도시입력한회원 FROM members;

-- ===== GROUP BY: 묶어서 집계 =====
-- 분야(category_id)별 책 수와 평균 가격
SELECT category_id, COUNT(*) AS 책수, AVG(price) AS 평균가
FROM books
GROUP BY category_id
ORDER BY category_id;

-- 도시별 회원 수
SELECT city, COUNT(*) AS 회원수 FROM members GROUP BY city ORDER BY 회원수 DESC;

-- 회원별 대출 횟수
SELECT member_id, COUNT(*) AS 대출횟수 FROM loans GROUP BY member_id ORDER BY 대출횟수 DESC;

-- ===== HAVING: 묶은 "다음에" 거르기 =====
-- 대출을 3번 이상 한 회원만. (WHERE 는 묶기 전, HAVING 은 묶은 후!)
SELECT member_id, COUNT(*) AS 대출횟수
FROM loans
GROUP BY member_id
HAVING COUNT(*) >= 3;

-- WHERE + GROUP BY + HAVING + ORDER BY 를 한 번에:
-- "2026년 10월 이후" 대출만 보고(WHERE), 회원별로 묶어서(GROUP BY), 2건 이상인 회원(HAVING)을 많은 순(ORDER BY)으로
SELECT member_id, COUNT(*) AS 최근대출
FROM loans
WHERE loaned_at >= '2026-10-01'
GROUP BY member_id
HAVING COUNT(*) >= 2
ORDER BY 최근대출 DESC;

-- ❌ 자주 하는 실수: GROUP BY 에 없는 칸을 그냥 SELECT 하기 (어느 줄의 title 을 보여줄지 모름)
SELECT category_id, title, COUNT(*) FROM books GROUP BY category_id;
