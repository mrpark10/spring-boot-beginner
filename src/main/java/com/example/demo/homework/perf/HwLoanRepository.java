package com.example.demo.homework.perf;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.lesson9.Loan;

/*
 * ===== 테스트와 JPA 성능 과제 =====  (테스트와JPA성능/ 각 장 연습문제)
 *
 * ▶ 채점: ./gradlew homework -Phw=perf    (5번은 직접 쓰는 테스트라 -Phw=perf 로 같이 돌아요)
 *
 * 1번 (7장) N+1 고치기 — HwPerfHomework.loanLines() 가 지금 SQL 을 1 + N 번 보내요.
 *      이 Repository 에 JOIN FETCH 쿼리 메서드를 만들고 loanLines() 가 그걸 쓰게 바꿔서
 *      SQL 을 딱 1번만 보내게 하세요. (결과 모양은 그대로)
 */
public interface HwLoanRepository extends JpaRepository<Loan, Long> {

	// TODO 1번: @Query("SELECT ... JOIN FETCH ...") 메서드

}
