package com.example.demo.perf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import java.time.LocalDate;
import java.util.List;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookResponse;
import com.example.demo.lesson9.Loan;
import com.example.demo.lesson9.Member;

/**
 * ===== 테스트와 JPA 성능 2장: JUnit 5 와 AssertJ 심화 =====
 * 스프링 없이 도는 순수 단위 테스트 — 0.0x 초에 끝나요.
 */
@DisplayName("2장 — JUnit 5 심화")
class JUnitAdvancedTest {

	private static final LocalDate LOANED = LocalDate.of(2026, 12, 1);

	private Loan newLoan() {
		return new Loan(new Member("철수", "a@b.com"), new Book("자바의 정석", "남궁성", 30000, 1), LOANED, 14);
	}

	/* ① 같은 테스트를 값만 바꿔서 여러 번 — @ParameterizedTest */
	@ParameterizedTest(name = "{0} 에 확인하면 연체? {1}")
	@CsvSource({
			"2026-12-14, false",
			"2026-12-15, false",     // 반납 기한 당일
			"2026-12-16, true",      // 하루 지남
			"2027-01-01, true"
	})
	void 연체_판단(LocalDate today, boolean expected) {
		assertThat(newLoan().isOverdue(today)).isEqualTo(expected);
	}

	@ParameterizedTest
	@ValueSource(ints = {0, -1, -100})
	void 재고가_없으면_대출할_수_없다(int stock) {
		Book book = new Book("품절", "저자", 1000, Math.max(stock, 0));
		assertThatThrownBy(book::decreaseStock).isInstanceOf(IllegalStateException.class);
	}

	/* ② 상황별로 묶기 — @Nested */
	@Nested
	@DisplayName("반납한 대출은")
	class Returned {

		@Test
		void 연체가_아니다() {
			Loan loan = newLoan();
			loan.giveBack(LocalDate.of(2026, 12, 20));
			assertThat(loan.isOverdue(LocalDate.of(2027, 1, 1))).isFalse();
		}

		@Test
		void 두_번_반납할_수_없다() {
			Loan loan = newLoan();
			loan.giveBack(LocalDate.of(2026, 12, 20));
			assertThatThrownBy(() -> loan.giveBack(LocalDate.of(2026, 12, 21)))
					.isInstanceOf(IllegalStateException.class)
					.hasMessageContaining("이미 반납");
		}
	}

	/* ③ AssertJ — 목록을 칸별로 한 번에 확인 */
	@Test
	void 목록_검증() {
		List<BookResponse> books = List.of(
				BookResponse.from(new Book("자바의 정석", "남궁성", 30000, 3)),
				BookResponse.from(new Book("품절 책", "저자", 10000, 0)));
		assertThat(books)
				.hasSize(2)
				.extracting(BookResponse::title, BookResponse::available)
				.containsExactly(tuple("자바의 정석", true), tuple("품절 책", false));
	}

	/* ④ 실패를 한 번에 다 보기 — SoftAssertions (첫 실패에서 멈추지 않아요) */
	@Test
	void 여러_칸_한꺼번에() {
		BookResponse r = BookResponse.from(new Book("자바의 정석", "남궁성", 30000, 3));
		SoftAssertions.assertSoftly(soft -> {
			soft.assertThat(r.title()).isEqualTo("자바의 정석");
			soft.assertThat(r.price()).isPositive();
			soft.assertThat(r.stock()).isBetween(1, 10);
		});
	}
}
