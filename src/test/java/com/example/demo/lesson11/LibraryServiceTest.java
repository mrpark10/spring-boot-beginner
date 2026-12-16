package com.example.demo.lesson11;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.lesson8.BookJpaService;
import com.example.demo.lesson8.BookRequest;
import com.example.demo.lesson9.LibraryService;
import com.example.demo.lesson9.LoanRequest;
import com.example.demo.lesson9.LoanResponse;
import com.example.demo.lesson9.MemberRequest;

/**
 * ===== 11강 ③ 통합 테스트 — 진짜 스프링 + 진짜 DB =====
 *
 * @SpringBootTest : 앱 전체를 띄워요 (느리지만 실제와 가장 비슷)
 * @Transactional  : 테스트마다 끝나면 ROLLBACK → 테스트끼리 데이터가 안 섞여요
 */
@SpringBootTest
@Transactional
class LibraryServiceTest {

	@Autowired
	LibraryService libraryService;

	@Autowired
	BookJpaService bookJpaService;

	Long newMember(String email) {
		return libraryService.join(new MemberRequest("테스터", email)).id();
	}

	Long newBook(int stock) {
		return bookJpaService.create(new BookRequest("테스트 책", "저자", 1000, stock)).id();
	}

	@Test
	void borrowAndReturn() {
		Long memberId = newMember("a@test.com");
		Long bookId = newBook(1);

		LoanResponse loan = libraryService.borrow(new LoanRequest(memberId, bookId));
		assertThat(loan.dueDate()).isEqualTo(loan.loanedAt().plusDays(14));  // 설정값 library.loan-days
		assertThat(bookJpaService.findById(bookId).stock()).isZero();

		libraryService.giveBack(loan.id());
		assertThat(bookJpaService.findById(bookId).stock()).isEqualTo(1);
	}

	@Test
	void cannotBorrowWhenNoStock() {
		Long first = newMember("b@test.com");
		Long second = newMember("c@test.com");
		Long bookId = newBook(1);
		libraryService.borrow(new LoanRequest(first, bookId));

		assertThatThrownBy(() -> libraryService.borrow(new LoanRequest(second, bookId)))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("모두 대출 중");
	}

	@Test
	void maxThreeBooks() {
		Long memberId = newMember("d@test.com");
		for (int i = 0; i < 3; i++) {
			libraryService.borrow(new LoanRequest(memberId, newBook(1)));
		}

		assertThatThrownBy(() -> libraryService.borrow(new LoanRequest(memberId, newBook(1))))
				.hasMessageContaining("3권까지만");
	}

	@Test
	void cannotReturnTwice() {
		Long loanId = libraryService.borrow(new LoanRequest(newMember("e@test.com"), newBook(1))).id();
		libraryService.giveBack(loanId);

		assertThatThrownBy(() -> libraryService.giveBack(loanId)).hasMessageContaining("이미 반납");
	}
}
