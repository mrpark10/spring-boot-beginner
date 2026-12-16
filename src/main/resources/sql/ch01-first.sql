-- ===== 1장. 첫 SQL — 데이터베이스와 인사하기 =====

-- 도서관 DB 에 어떤 테이블(표)이 있는지 볼까요?
SHOW TABLES;

-- books 표의 칸(열) 구성을 봐요. COLUMN_NAME=칸 이름, TYPE=자료형
SHOW COLUMNS FROM books;

-- 책 전부 보기. * 는 "모든 칸" 이라는 뜻이에요.
SELECT * FROM books;

-- 회원 수 세기
SELECT COUNT(*) FROM members;
