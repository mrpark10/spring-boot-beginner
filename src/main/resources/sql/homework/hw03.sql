-- =====================================================
-- 3장 SQL 과제   (데이터베이스/03-함수와집계.md 연습문제)
--
-- [번호] 아래 빈 줄에 SQL 을 쓰세요. 문장 끝에는 꼭 ; 를 붙여요.
--   실행(결과 보기): ./gradlew -q runSql --args=hw03
--   채점          : ./gradlew homework -Phw=sql
-- 채점기는 칸 이름(별칭)은 안 보고, 나온 값과 순서만 봐요.
-- 표 구조가 궁금하면: 데이터베이스/01-데이터베이스란.md 또는 src/main/resources/sql/library-schema.sql
-- =====================================================

-- [1] 아직 반납 안 된 대출은 몇 건?


-- [2] 분야(category_id)별 총 재고를 많은 순으로. (category_id, 총재고)


-- [3] 2번 이상 대출된 책의 book_id 와 횟수 (많은 순, 같으면 book_id 순).


-- [4] 등급(grade)별 회원 수와 가장 이른 출생년도. (grade, 회원수, 최고령출생 / 등급 순)


-- [5] 대출마다 id, due_date, returned_at, 상태('대출중' / '늦게반납' / '정상반납')를 id 순으로.


-- [6] 월별 대출 건수 (월, 건수 / 월 순).


-- [7] 아래 쿼리는 왜 에러일까요? 고친 쿼리를 쓰세요. (member_id, cnt)
--     SELECT member_id, COUNT(*) AS cnt FROM loans WHERE cnt >= 3 GROUP BY member_id;
--     이유:

