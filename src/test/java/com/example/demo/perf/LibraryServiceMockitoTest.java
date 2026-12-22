package com.example.demo.perf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.lesson12.LibraryProperties;
import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaService;
import com.example.demo.lesson9.LibraryService;
import com.example.demo.lesson9.Loan;
import com.example.demo.lesson9.LoanRepository;
import com.example.demo.lesson9.LoanRequest;
import com.example.demo.lesson9.LoanResponse;
import com.example.demo.lesson9.Member;
import com.example.demo.lesson9.MemberRepository;

/**
 * ===== 테스트와 JPA 성능 3장: Mockito — 스프링·DB 없이 Service 규칙만 테스트 =====
 *
 * 9강 LibraryService 의 대출 규칙을 확인해요. Repository 는 가짜(mock)로 바꿔서
 * "DB 에 이런 데이터가 있다고 치고" 를 정해 줘요 (given). 0.1초도 안 걸려요.
 */
@ExtendWith(MockitoExtension.class)
class LibraryServiceMockitoTest {

	@Mock
	MemberRepository memberRepository;
	@Mock
	LoanRepository loanRepository;
	@Mock
	BookJpaService bookJpaService;

	LibraryService libraryService;

	@BeforeEach
	void setUp() {
		LibraryProperties properties = new LibraryProperties(14, 3, "hi", "uploads");   // record 는 진짜로
		libraryService = new LibraryService(memberRepository, loanRepository, bookJpaService, properties);
	}

	@Test
	void 재고가_없으면_409_이고_저장하지_않는다() {
		given(memberRepository.findById(1L)).willReturn(Optional.of(new Member("철수", "a@b.com")));
		given(bookJpaService.getBook(7L)).willReturn(new Book("품절 책", "저자", 1000, 0));

		assertThatThrownBy(() -> libraryService.borrow(new LoanRequest(1L, 7L)))
				.isInstanceOf(ResponseStatusException.class)
				.hasMessageContaining("모두 대출 중");
		verify(loanRepository, never()).save(any());           // ⭐ "저장이 안 불렸다" 까지 확인
	}

	@Test
	void 세_권_빌린_사람은_더_못_빌린다() {
		given(memberRepository.findById(1L)).willReturn(Optional.of(new Member("철수", "a@b.com")));
		given(bookJpaService.getBook(7L)).willReturn(new Book("책", "저자", 1000, 5));
		given(loanRepository.countByMemberIdAndReturnedAtIsNull(any())).willReturn(3L);

		assertThatThrownBy(() -> libraryService.borrow(new LoanRequest(1L, 7L)))
				.hasMessageContaining("3권까지만");
	}

	@Test
	void 대출하면_재고가_줄고_14일_뒤가_기한() {
		Book book = new Book("자바의 정석", "남궁성", 30000, 2);
		given(memberRepository.findById(1L)).willReturn(Optional.of(new Member("철수", "a@b.com")));
		given(bookJpaService.getBook(7L)).willReturn(book);
		given(loanRepository.save(any(Loan.class))).willAnswer(invocation -> invocation.getArgument(0));  // 받은 걸 그대로 돌려주기

		LoanResponse response = libraryService.borrow(new LoanRequest(1L, 7L));

		assertThat(book.getStock()).isEqualTo(1);
		ArgumentCaptor<Loan> saved = ArgumentCaptor.forClass(Loan.class);   // save 에 무엇이 넘어갔나 붙잡기
		verify(loanRepository).save(saved.capture());
		assertThat(saved.getValue().getDueDate()).isEqualTo(saved.getValue().getLoanedAt().plusDays(14));
		assertThat(response.bookTitle()).isEqualTo("자바의 정석");
	}
}
