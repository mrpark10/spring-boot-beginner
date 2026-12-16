-- ===== 10장. 인덱스 — 책의 "찾아보기" 페이지 =====
-- (속도 차이는 데이터가 많아야 보여요 → DbCh10Index.java 에서 10만 줄로 실험해요)

-- 인덱스 목록 보기: PK, UNIQUE, FK 에는 DB 가 자동으로 인덱스를 만들어 줘요
SELECT index_name, table_name, column_name
FROM information_schema.index_columns
WHERE table_name = 'members'
ORDER BY index_name;

-- EXPLAIN: "이 쿼리를 어떻게 실행할 계획이야?" 물어보기
-- 인덱스 없는 칸으로 찾기 → 처음부터 끝까지 다 훑어요 (tableScan)
EXPLAIN SELECT * FROM members WHERE name = '이영희';

-- 인덱스 만들기
CREATE INDEX idx_members_name ON members (name);

-- 이제 인덱스를 써요 (🚀 idx_members_name)
EXPLAIN SELECT * FROM members WHERE name = '이영희';

-- [복합 인덱스] (member_id, returned_at) — "이 회원의 안 돌려준 책" 을 자주 찾을 때
CREATE INDEX idx_loans_member_returned ON loans (member_id, returned_at);

EXPLAIN SELECT * FROM loans WHERE member_id = 1 AND returned_at IS NULL;

-- 😱 인덱스를 못 쓰는 경우 ①: 칸에 함수를 씌우면 (인덱스는 "원래 값" 순서로 정리돼 있어서)
EXPLAIN SELECT * FROM members WHERE UPPER(name) = '이영희';

-- 😱 ②: LIKE 가 % 로 시작하면 (사전에서 "~수" 로 끝나는 단어 찾기와 같아요)
EXPLAIN SELECT * FROM members WHERE name LIKE '%수';

-- ✅ LIKE 가 글자로 시작하면 써요
EXPLAIN SELECT * FROM members WHERE name LIKE '김%';

-- 인덱스 지우기
DROP INDEX idx_members_name;
