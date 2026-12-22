package com.example.demo.perf;

import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.lesson9.Loan;

/*
 * ===== 테스트와 JPA 성능 7장: N+1 을 푸는 4가지 방법 =====
 *
 *   findAll()            → 대출 목록 1번 + 회원·책을 하나씩 N번  (N+1 😱)
 *   findAllFetchJoin()   → JOIN FETCH 로 한 번에                  (1번)
 *   findAllWithGraph()   → @EntityGraph 로 "같이 가져와" 표시     (1번)
 *   findRows()           → 필요한 칸만 DTO 로                     (1번, 가장 가벼움)
 *   (+ default_batch_fetch_size: 하나씩 대신 IN (...) 으로 묶어서 — 7장 문서)
 */
public interface PerfLoanRepository extends JpaRepository<Loan, Long> {

	@Query("SELECT l FROM Loan l JOIN FETCH l.member JOIN FETCH l.book ORDER BY l.id")
	List<Loan> findAllFetchJoin();

	@EntityGraph(attributePaths = {"member", "book"})
	@Query("SELECT l FROM Loan l ORDER BY l.id")
	List<Loan> findAllWithGraph();

	/* 엔티티 대신 record 로 — 필요한 칸만 SELECT, 영속성 컨텍스트에도 안 올라가요 */
	@Query("""
			SELECT new com.example.demo.perf.LoanRow(l.id, m.name, b.title, l.dueDate)
			FROM Loan l JOIN l.member m JOIN l.book b
			ORDER BY l.id
			""")
	List<LoanRow> findRows();
}
