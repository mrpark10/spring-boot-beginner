package com.example.demo.homework.perf;

import static org.assertj.core.api.Assertions.fail;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/*
 * ===== 테스트와 JPA 성능 과제 5번 (3장) — Mockito 테스트를 직접 쓰세요 =====
 *
 * 대상: 5강의 com.example.demo.lesson5.BookService (BookRepository 를 생성자로 받아요)
 *   - BookRepository 를 @Mock 으로, BookService 는 new BookService(bookRepository) 로 만들기
 *   - 클래스 위에 @ExtendWith(MockitoExtension.class)
 * 각 메서드의 fail(...) 을 지우고 채우세요. 다 쓰고 ./gradlew homework -Phw=perf → 전부 PASSED 면 끝!
 * 참고: src/test/java/com/example/demo/perf/LibraryServiceMockitoTest.java
 */
@Tag("homework")
@DisplayName("성능 과제 5번 — 내가 쓴 Mockito 테스트")
class HwMockitoTest {

	@Test
	@DisplayName("5-①: 제목이 빈칸이면 ResponseStatusException 이고, save 는 불리지 않는다")
	void blankTitle() {
		fail("TODO: 직접 써 보세요 (assertThatThrownBy + verify(bookRepository, never()).save(any(), any()))");
	}

	@Test
	@DisplayName("5-②: 없는 책을 찾으면 ResponseStatusException (404)")
	void notFound() {
		fail("TODO: 직접 써 보세요 (given(bookRepository.findById(9L)).willReturn(Optional.empty()))");
	}

	@Test
	@DisplayName("5-③: 정상 등록이면 save 가 제목·저자로 한 번 불린다")
	void create() {
		fail("TODO: 직접 써 보세요 (verify(bookRepository).save(\"제목\", \"저자\"))");
	}
}
