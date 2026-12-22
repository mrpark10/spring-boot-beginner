package com.example.demo.homework.perf;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Slice;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;
import com.example.demo.lesson9.Loan;
import com.example.demo.lesson9.LoanRepository;
import com.example.demo.lesson9.Member;
import com.example.demo.lesson9.MemberRepository;
import com.example.demo.perf.QueryCounter;

import jakarta.persistence.EntityManager;

@Tag("homework")
@DisplayName("테스트와 JPA 성능 과제")
@SpringBootTest
@Transactional
class PerfHomeworkGrader {

	@Autowired
	HwPerfHomework homework;
	@Autowired
	LoanRepository loanRepository;
	@Autowired
	MemberRepository memberRepository;
	@Autowired
	BookJpaRepository bookJpaRepository;
	@Autowired
	EntityManager em;

	@Test
	@DisplayName("1번: N+1 고치기 — 대출 6건, SQL 1번")
	void nPlusOne() {
		List<Book> books = bookJpaRepository.findAll();
		for (int i = 0; i < 6; i++) {
			Member m = memberRepository.save(new Member("학생" + i, "hw-perf-" + i + "@example.com"));
			loanRepository.save(new Loan(m, books.get(i % books.size()), LocalDate.of(2026, 12, 1), 14));
		}
		em.flush();
		em.clear();

		QueryCounter.start();
		List<String> lines = homework.loanLines();
		int queries = QueryCounter.count();

		assertThat(lines).hasSize(6).first().isEqualTo("학생0 - " + books.get(0).getTitle());
		assertThat(queries).as("SQL 개수 (지금 1 + N 이면 13)").isEqualTo(1);
	}

	@Test
	@DisplayName("2번: 동적 검색 (Specification)")
	void search() {
		assertThat(homework.search("스프링", null)).containsExactly("스프링 부트 입문");
		assertThat(homework.search("조영호", null)).as("저자로도").containsExactly("객체지향의 사실과 오해");
		assertThat(homework.search(null, 25000)).containsExactly("객체지향의 사실과 오해", "데이터베이스 첫걸음");
		assertThat(homework.search("의", 25000)).as("두 조건 함께").containsExactly("객체지향의 사실과 오해");
		assertThat(homework.search(null, null)).as("조건 없으면 전부 (싼 순)").hasSize(5).first().isEqualTo("객체지향의 사실과 오해");
	}

	@Test
	@DisplayName("3번: 벌크 UPDATE — SQL 1번, 바로 다음 조회에 새 재고")
	void bulk() {
		int before = bookJpaRepository.findById(1L).orElseThrow().getStock();   // 1차 캐시에 올려 두기
		QueryCounter.start();
		int updated = homework.restockAll(10);
		int queries = QueryCounter.count();

		assertThat(updated).isEqualTo(5);
		assertThat(queries).as("UPDATE 1번").isEqualTo(1);
		assertThat(bookJpaRepository.findById(1L).orElseThrow().getStock())
				.as("clearAutomatically 가 없으면 1차 캐시의 옛 값이 보여요").isEqualTo(before + 10);
	}

	@Test
	@DisplayName("4번: Slice — 비싼 순 2권, 다음 있음, SQL 1번")
	void slice() {
		QueryCounter.start();
		Slice<String> first = homework.expensiveFirstPage(2);
		int queries = QueryCounter.count();

		assertThat(first.getContent()).containsExactly("AWS 시작하기", "자바의 정석");
		assertThat(first.hasNext()).isTrue();
		assertThat(queries).as("COUNT 없이 1번 (Page 면 2번)").isEqualTo(1);
		assertThat(homework.expensiveFirstPage(5).hasNext()).isFalse();
	}
}
