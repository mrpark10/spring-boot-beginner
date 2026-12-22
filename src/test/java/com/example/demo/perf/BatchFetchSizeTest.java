package com.example.demo.perf;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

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
 * 7장: default_batch_fetch_size — 코드를 안 바꾸고 설정 한 줄로 N+1 을 "1 + 1" 로
 *   회원을 하나씩 SELECT 하는 대신  WHERE id IN (?, ?, ..., ?) 로 묶어서
 */
@DataJpaTest(properties = "spring.jpa.properties.hibernate.default_batch_fetch_size=100")
class BatchFetchSizeTest {

	@Autowired
	PerfLoanRepository loanRepository;
	@Autowired
	MemberRepository memberRepository;
	@Autowired
	BookJpaRepository bookJpaRepository;
	@Autowired
	EntityManager em;

	@Test
	void IN_으로_묶어서_가져온다() {
		List<Book> books = bookJpaRepository.findAll();
		for (int i = 0; i < 10; i++) {
			Member m = memberRepository.save(new Member("회원" + i, "batch-" + i + "@example.com"));
			loanRepository.save(new Loan(m, books.get(i % books.size()), LocalDate.of(2026, 12, 1), 14));
		}
		em.flush();
		em.clear();

		QueryCounter.start();
		loanRepository.findAll(Sort.by("id")).forEach(l -> {
			l.getMember().getName();
			l.getBook().getTitle();
		});
		assertThat(QueryCounter.count()).as("대출 1 + 회원 IN 1 + 책 IN 1").isEqualTo(3);
		assertThat(QueryCounter.queries().get(1)).contains(" in (");
	}
}
