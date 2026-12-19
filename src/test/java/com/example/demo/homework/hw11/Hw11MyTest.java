package com.example.demo.homework.hw11;

import static org.assertj.core.api.Assertions.fail;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.example.demo.homework.HomeworkGrader;

/*
 * ===== 11강 과제 — 테스트 쓰기 =====  (강의/11-테스트.md 연습 문제)
 *
 * 11강 과제는 "채점기" 가 없어요. 이 파일에 내가 테스트를 직접 쓰는 게 과제예요!
 * 각 메서드의 fail(...) 줄을 지우고 given → when → then 으로 채우세요.
 * 다 쓰고 ./gradlew homework -Phw=11 을 돌려서 전부 초록(PASSED)이면 끝.
 *
 * 이 클래스는 HomeworkGrader 를 물려받아서 mockMvc 를 바로 쓸 수 있고,
 * 테스트가 끝나면 DB 가 원래대로 돌아가요(@Transactional → ROLLBACK).
 * 참고 예제: src/test/java/com/example/demo/lesson11/
 *
 * ------------------------------------------------------------------
 * 1번. Loan.isOverdue 의 단위 테스트
 *      Loan 은 new Loan(member, book, loanedAt, 14) 로 만들 수 있어요.
 *      member, book 은 new Member("철수", "a@b.com"), new Book("책", "저자", 10000, 1)
 *      날짜는 LocalDate.of(2026, 12, 1) 처럼 고정값으로!
 * 2번. GET /lesson8/books/999 가 404 인지 MockMvc 로 확인
 * 3번. "같은 책을 같은 사람이 두 번 빌릴 수 없다(409)" 는 새 규칙.
 *      테스트를 먼저 쓰고 → 돌려서 실패(❌) 확인 → lesson9 LibraryService 를 고쳐서 통과(✅)
 *      (힌트: libraryService.borrow(new LoanRequest(memberId, bookId)) 를 두 번,
 *             assertThatThrownBy(...).isInstanceOf(ResponseStatusException.class))
 * ------------------------------------------------------------------
 */
@DisplayName("11강 과제 — 내가 쓴 테스트")
class Hw11MyTest extends HomeworkGrader {

	@Test
	@DisplayName("1번-①: 기한 다음 날이면 연체")
	void overdueAfterDueDate() {
		fail("TODO: 직접 써 보세요");
	}

	@Test
	@DisplayName("1번-②: 기한 당일은 연체 아님")
	void notOverdueOnDueDate() {
		fail("TODO: 직접 써 보세요");
	}

	@Test
	@DisplayName("1번-③: 반납했으면 연체 아님")
	void notOverdueWhenReturned() {
		fail("TODO: 직접 써 보세요");
	}

	@Test
	@DisplayName("2번: GET /lesson8/books/999 → 404")
	void bookNotFound() throws Exception {
		fail("TODO: 직접 써 보세요");
	}

	@Test
	@DisplayName("3번: 같은 책을 두 번 빌리면 409")
	void cannotBorrowSameBookTwice() {
		fail("TODO: 직접 써 보세요");
	}
}
