-- ===== 11장. 트랜잭션 — "전부 아니면 전무" =====
-- (두 사람이 동시에 쓰는 실험은 DbCh11Transaction.java 에서 해요)

-- 대출 = ① 재고 -1  ② 대출 기록 추가. 둘이 한 몸이어야 해요!
SELECT id, title, stock FROM books WHERE id = 8;

-- [성공 시나리오] 묶음 시작 → 두 작업 → COMMIT(확정)
SET AUTOCOMMIT FALSE;

UPDATE books SET stock = stock - 1 WHERE id = 8;

INSERT INTO loans (member_id, book_id, loaned_at, due_date) VALUES (7, 8, '2026-12-01', '2026-12-15');

COMMIT;

SELECT id, title, stock FROM books WHERE id = 8;

-- [실패 시나리오] 재고는 줄였는데, 대출 기록에서 문제 발생(없는 회원 999)!
UPDATE books SET stock = stock - 1 WHERE id = 11;

SELECT id, title, stock FROM books WHERE id = 11;

-- ❌ 없는 회원(999)이라 에러!
INSERT INTO loans (member_id, book_id, loaned_at, due_date) VALUES (999, 11, '2026-12-01', '2026-12-15');

-- 에러가 났으니 ROLLBACK(없던 일로) → 줄였던 재고가 돌아와요
ROLLBACK;

SELECT id, title, stock FROM books WHERE id = 11;

-- 원래대로 "한 문장 = 한 트랜잭션(자동 커밋)" 으로 돌려놓기
SET AUTOCOMMIT TRUE;

-- [원자적 업데이트] 재고가 남아 있을 때만 줄이기 — 동시에 빌려도 음수가 안 돼요 ⭐
UPDATE books SET stock = stock - 1 WHERE id = 8 AND stock > 0;

SELECT id, title, stock FROM books WHERE id = 8;
