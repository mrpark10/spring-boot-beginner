package com.example.demo.lesson11;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;

/**
 * ===== 11강 ② 저장소 테스트 — @DataJpaTest =====
 *
 * JPA 와 DB 관련 부품만 띄워요 (Controller, Service 는 안 띄움 → 빠름).
 * 테스트가 끝나면 자동으로 ROLLBACK 돼서 다음 테스트에 영향이 없어요.
 * Flyway 의 V2 연습 데이터(책 5권)가 들어 있는 상태에서 시작해요.
 */
@DataJpaTest
class BookJpaRepositoryTest {

	@Autowired
	BookJpaRepository bookJpaRepository;

	@Test
	void saveAndFind() {
		Book saved = bookJpaRepository.save(new Book("테스트 책", "테스터", 1000, 1));

		assertThat(saved.getId()).isNotNull();  // DB 가 id 를 채워 줬어요
		assertThat(bookJpaRepository.findById(saved.getId())).isPresent();
	}

	@Test
	void queryMethods() {
		List<Book> found = bookJpaRepository.findByTitleContaining("자바");
		assertThat(found).extracting(Book::getTitle).containsExactly("자바의 정석");

		List<Book> cheap = bookJpaRepository.findByPriceLessThanEqualOrderByPriceAsc(25000);
		assertThat(cheap).extracting(Book::getPrice).containsExactly(20000, 25000);
	}

	@Test
	void paging() {
		Page<Book> page = bookJpaRepository.findByTitleContainingOrAuthorContaining("", "",
				PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "price")));

		assertThat(page.getTotalElements()).isEqualTo(5);
		assertThat(page.getTotalPages()).isEqualTo(3);
		assertThat(page.getContent()).extracting(Book::getTitle).containsExactly("AWS 시작하기", "자바의 정석");
	}
}
