package com.example.demo.perf;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Sort;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;
import com.example.demo.lesson9.Loan;
import com.example.demo.lesson9.Member;
import com.example.demo.lesson9.MemberRepository;

import jakarta.persistence.EntityManager;

/**
 * ===== 테스트와 JPA 성능 7장: "SQL 몇 번?" 을 테스트로 고정하기 =====
 *
 * N+1 은 기능은 멀쩡해서 눈치채기 어려워요. 쿼리 개수를 테스트로 박아 두면
 * 누가 실수로 fetch join 을 지워도 테스트가 빨개져서 바로 알아요.
 */
@DataJpaTest
class NPlusOneQueryCountTest {

	@Autowired
	PerfLoanRepository loanRepository;
	@Autowired
	MemberRepository memberRepository;
	@Autowired
	BookJpaRepository bookJpaRepository;
	@Autowired
	EntityManager em;

	@BeforeEach
	void seed() {
		List<Book> books = bookJpaRepository.findAll();
		for (int i = 0; i < 10; i++) {
			Member m = memberRepository.save(new Member("회원" + i, "n1-" + i + "@example.com"));
			loanRepository.save(new Loan(m, books.get(i % books.size()), LocalDate.of(2026, 12, 1), 14));
		}
		em.flush();
		em.clear();          // ⭐ 1차 캐시를 비워야 진짜 SELECT 가 나가요
	}

	private int countWhile(Runnable action) {
		QueryCounter.start();
		action.run();
		return QueryCounter.count();
	}

	@Test
	void 그냥_findAll_은_N_더하기_1() {
		int queries = countWhile(() -> loanRepository.findAll(Sort.by("id"))
				.forEach(l -> l.getMember().getName()));
		assertThat(queries).as("대출 1번 + 회원 10명을 하나씩").isEqualTo(1 + 10);
	}

	@Test
	void fetch_join_과_EntityGraph_와_DTO_는_1번() {
		assertThat(countWhile(() -> loanRepository.findAllFetchJoin().forEach(l -> l.getMember().getName()))).isEqualTo(1);
		em.clear();
		assertThat(countWhile(() -> loanRepository.findAllWithGraph().forEach(l -> l.getBook().getTitle()))).isEqualTo(1);
		em.clear();
		assertThat(countWhile(loanRepository::findRows)).isEqualTo(1);
	}
}
