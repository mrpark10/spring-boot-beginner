-- ===== 2장. SELECT — 원하는 데이터 꺼내기 =====

-- 1) 원하는 칸만 골라 보기
SELECT title, author, price FROM books;

-- 2) 별칭(AS): 결과 칸 이름을 바꿔요
SELECT title AS 제목, price AS 가격 FROM books;

-- 3) WHERE: 조건에 맞는 줄만 (IT 분야 = category_id 2)
SELECT title, price FROM books WHERE category_id = 2;

-- 4) 비교 연산자: 2만 원 이상인 책
SELECT title, price FROM books WHERE price >= 20000;

-- 5) AND: 두 조건 모두 / OR: 둘 중 하나
SELECT title, price, stock FROM books WHERE price < 20000 AND stock >= 2;

SELECT name, city FROM members WHERE city = '서울' OR city = '세종';

-- 6) IN: 여러 값 중 하나 (위의 OR 를 짧게)
SELECT name, city FROM members WHERE city IN ('서울', '세종');

-- 7) BETWEEN: 범위 (양 끝 포함!)  2010년 ~ 2020년에 나온 책
SELECT title, published_year FROM books WHERE published_year BETWEEN 2010 AND 2020;

-- 8) LIKE: 글자 패턴.  % = 아무 글자 0개 이상, _ = 아무 글자 딱 1개
SELECT title FROM books WHERE title LIKE '%의%';

SELECT name FROM members WHERE name LIKE '이__';

-- 9) NULL 은 = 로 비교하면 안 돼요! (결과가 0줄이 나와요)
SELECT name, city FROM members WHERE city = NULL;

-- IS NULL / IS NOT NULL 로 물어봐야 해요
SELECT name, city FROM members WHERE city IS NULL;

-- 10) ORDER BY: 정렬. ASC = 오름차순(기본), DESC = 내림차순
SELECT title, price FROM books ORDER BY price DESC;

-- 여러 기준: 가격 비싼 순, 가격이 같으면 제목 가나다순
SELECT title, price FROM books ORDER BY price DESC, title ASC;

-- 11) LIMIT: 위에서 몇 줄만. "가장 비싼 책 3권"
SELECT title, price FROM books ORDER BY price DESC LIMIT 3;

-- LIMIT 3 OFFSET 3 : 3줄 건너뛰고 3줄 (= 2페이지)
SELECT title, price FROM books ORDER BY price DESC LIMIT 3 OFFSET 3;

-- 12) DISTINCT: 중복 제거. 회원들이 사는 도시 목록
SELECT DISTINCT city FROM members;

-- 13) 계산한 값도 꺼낼 수 있어요: 10% 할인 가격
SELECT title, price, price * 0.9 AS 할인가 FROM books WHERE category_id = 2;
