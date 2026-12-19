package com.example.demo.homework.hw9;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import com.example.demo.homework.HomeworkGrader;
import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;
import com.example.demo.lesson9.Loan;
import com.example.demo.lesson9.LoanRepository;
import com.example.demo.lesson9.Member;
import com.example.demo.lesson9.MemberRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

@DisplayName("9강 과제")
@TestPropertySource(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
class Hw9Grader extends HomeworkGrader {

	@Autowired
	EntityManager entityManager;
	@Autowired
	EntityManagerFactory entityManagerFactory;
	@Autowired
	MemberRepository memberRepository;
	@Autowired
	BookJpaRepository bookJpaRepository;
	@Autowired
	LoanRepository loanRepository;

	private Member member(String name) {
		return memberRepository.findAll().stream().filter(m -> m.getName().equals(name)).findFirst().orElseThrow();
	}

	private Book book(String title) {
		return bookJpaRepository.findAll().stream().filter(b -> b.getTitle().equals(title)).findFirst().orElseThrow();
	}

	@Test
	@DisplayName("1번: GET /hw9/books/{bookId}/loans — 빌린 사람 목록 (SQL 2번 이하)")
	void loansOfBook() throws Exception {
		Book java = book("자바의 정석");
		loanRepository.save(new Loan(member("철수"), java, LocalDate.now(), 14));
		loanRepository.save(new Loan(member("영희"), java, LocalDate.now(), 14));
		loanRepository.save(new Loan(member("철수"), book("AWS 시작하기"), LocalDate.now(), 14));
		entityManager.flush();
		entityManager.clear();  // 1차 캐시를 비워야 진짜 SQL 개수를 셀 수 있어요

		Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
		stats.clear();
		mockMvc.perform(get("/hw9/books/" + java.getId() + "/loans"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].memberName", contains("철수", "영희")))
				.andExpect(jsonPath("$[*].bookTitle", contains("자바의 정석", "자바의 정석")));
		assertThat(stats.getPrepareStatementCount())
				.as("이 요청에서 나간 SQL 개수 (N+1 이면 3개 이상)")
				.isLessThanOrEqualTo(2);
	}

	@Test
	@DisplayName("2번: POST /hw9/loans/{id}/extend — 7일 연장")
	void extend() throws Exception {
		LocalDate today = LocalDate.now();
		Loan loan = loanRepository.save(new Loan(member("철수"), book("자바의 정석"), today, 14));
		entityManager.flush();

		mockMvc.perform(post("/hw9/loans/" + loan.getId() + "/extend"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.dueDate").value(today.plusDays(21).toString()));
		entityManager.flush();
		entityManager.clear();
		assertThat(loanRepository.findById(loan.getId()).orElseThrow().getDueDate())
				.as("DB 에 저장된 반납 기한").isEqualTo(today.plusDays(21));
	}

	@Test
	@DisplayName("2번: 없는 대출 404 · 반납한 대출 409 · 연체 중 409")
	void extendFails() throws Exception {
		LocalDate today = LocalDate.now();
		Loan returned = new Loan(member("철수"), book("자바의 정석"), today, 14);
		returned.giveBack(today);
		loanRepository.save(returned);
		Loan overdue = loanRepository.save(new Loan(member("영희"), book("AWS 시작하기"), today.minusDays(20), 14));
		entityManager.flush();

		mockMvc.perform(post("/hw9/loans/99999/extend")).andExpect(status().isNotFound());
		mockMvc.perform(post("/hw9/loans/" + returned.getId() + "/extend")).andExpect(status().isConflict());
		mockMvc.perform(post("/hw9/loans/" + overdue.getId() + "/extend")).andExpect(status().isConflict());
	}
}
