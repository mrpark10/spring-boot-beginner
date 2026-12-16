-- ===== 9장. 정규화 — 표를 잘 나누는 법 =====

-- 😱 정규화 "전": 엑셀처럼 한 표에 다 넣은 대출 장부
CREATE TABLE loan_sheet (
    loan_no      INT,
    member_name  VARCHAR(50),
    member_phone VARCHAR(20),
    book_titles  VARCHAR(200),   -- "아몬드, 코스모스" ← 한 칸에 여러 값! (1NF 위반)
    category     VARCHAR(30),
    loaned_at    DATE
);

INSERT INTO loan_sheet VALUES
    (1, '김철수', '010-1111-1111', '아몬드, 코스모스', '소설, 과학', '2026-11-01'),
    (2, '김철수', '010-1111-1111', '자바의 정석', 'IT', '2026-11-05'),
    (3, '이영희', '010-2222-2222', '아몬드', '소설', '2026-11-07');

SELECT * FROM loan_sheet;

-- 문제 ① 수정 이상: 철수 전화번호가 바뀌면 여러 줄을 다 고쳐야 해요. 하나라도 빼먹으면?
UPDATE loan_sheet SET member_phone = '010-9999-9999' WHERE loan_no = 1;

SELECT DISTINCT member_name, member_phone FROM loan_sheet WHERE member_name = '김철수';

-- → 철수 전화번호가 두 개가 됐어요! 어느 게 진짜죠? 😵

-- 문제 ② 검색이 어려워요: '코스모스' 를 빌린 사람? LIKE 로 찾으면 '코스모스 2' 도 걸려요
SELECT member_name FROM loan_sheet WHERE book_titles LIKE '%코스모스%';

-- ✅ 정규화 "후": 한 가지 사실은 한 곳에만!
--   회원 정보 → members (전화번호는 여기 한 곳에만)
--   책 정보   → books
--   대출      → loans (회원 id, 책 id 만 가리킴, 책 1권 = 1줄)
-- 우리 도서관 DB 가 바로 이렇게 생겼어요. 같은 질문을 정규화된 표로:
SELECT DISTINCT m.name
FROM loans l
JOIN members m ON l.member_id = m.id
JOIN books b ON l.book_id = b.id
WHERE b.title = '코스모스';

-- 철수의 정보는 members 에 딱 한 줄 → 고칠 곳도 한 곳
SELECT * FROM members WHERE name = '김철수';

DROP TABLE loan_sheet;
