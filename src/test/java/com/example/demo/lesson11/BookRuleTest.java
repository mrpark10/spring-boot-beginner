package com.example.demo.lesson11;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.demo.lesson8.Book;

/**
 * ===== 11강 ① 단위 테스트 — 스프링 없이, 아주 빠르게 =====
 *
 * Book 의 규칙(재고는 음수가 될 수 없다)만 검사해요.
 * 서버도 DB 도 안 띄우니까 0.01초 만에 끝나요. 테스트의 대부분은 이렇게 짜는 게 좋아요.
 *
 * 모양: given(준비) → when(실행) → then(확인)
 */
class BookRuleTest {

	@Test
	@DisplayName("대출하면 재고가 1 줄어든다")
	void decreaseStock() {
		// given
		Book book = new Book("코스모스", "칼 세이건", 19800, 2);
		// when
		book.decreaseStock();
		// then
		assertThat(book.getStock()).isEqualTo(1);
	}

	@Test
	@DisplayName("재고가 0이면 대출할 수 없다")
	void cannotDecreaseWhenEmpty() {
		Book book = new Book("코스모스", "칼 세이건", 19800, 0);

		assertThatThrownBy(book::decreaseStock)
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("남은 책이 없어요");
	}

	@Test
	@DisplayName("PATCH: null 인 칸은 그대로 둔다")
	void changeOnlyGivenFields() {
		Book book = new Book("코스모스", "칼 세이건", 19800, 1);

		book.changeInfo(null, null, 15000);

		assertThat(book.getTitle()).isEqualTo("코스모스");
		assertThat(book.getPrice()).isEqualTo(15000);
	}
}
