package com.example.demo.lesson9;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/*
 * ===== 9강: N+1 문제와 join fetch =====
 *
 * findAll() 로 대출 10건을 꺼내고, 각 대출의 회원 이름을 쓰면...
 *   SELECT * FROM loans                    ← 1번
 *   SELECT * FROM members WHERE id = 1     ← 대출마다 1번씩
 *   SELECT * FROM members WHERE id = 2     ← ...
 *   → 1 + N 번! (대출 1000건이면 1001번 😱)
 *
 * join fetch 를 쓰면 처음부터 JOIN 으로 한 번에 가져와요.
 *   SELECT l.*, m.*, b.* FROM loans l JOIN members m ... JOIN books b ...  ← 딱 1번
 *
 * GET /lesson9/loans          → join fetch (1번)
 * GET /lesson9/loans?slow=true → findAll (1+N번) — 콘솔 SQL 개수를 비교해 보세요!
 */
public interface LoanRepository extends JpaRepository<Loan, Long> {

	// 아직 반납 안 한 대출 수: SELECT COUNT(*) FROM loans WHERE member_id = ? AND returned_at IS NULL
	long countByMemberIdAndReturnedAtIsNull(Long memberId);

	@Query("SELECT l FROM Loan l JOIN FETCH l.member JOIN FETCH l.book ORDER BY l.id")
	List<Loan> findAllWithMemberAndBook();

	@Query("SELECT l FROM Loan l JOIN FETCH l.book WHERE l.member.id = :memberId ORDER BY l.id")
	List<Loan> findByMemberIdWithBook(@Param("memberId") Long memberId);

	@Query("""
			SELECT l FROM Loan l JOIN FETCH l.member JOIN FETCH l.book
			WHERE l.returnedAt IS NULL AND l.dueDate < :today
			ORDER BY l.dueDate
			""")
	List<Loan> findOverdue(@Param("today") LocalDate today);
}
