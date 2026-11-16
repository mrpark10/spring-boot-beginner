package com.example.demo.lesson5;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

/*
 * ===== Repository: 데이터 저장/조회 담당 =====
 *
 * "어디에, 어떻게 저장하는지"만 신경 쓰는 계층입니다.
 * 지금은 List 에 저장하지만, 나중에 진짜 DB(MySQL 등)로 바꿀 때
 * 이 파일만 고치면 되고 Service, Controller 는 손댈 필요가 없어요.
 * → 이게 계층을 나누는 가장 큰 이유입니다.
 *
 * @Repository : "이건 저장소야" 라고 스프링에 등록하는 표시
 */
@Repository
public class BookRepository {

	private final List<Book> books = new ArrayList<>();
	private long nextId = 1;

	public Book save(String title, String author) {
		Book book = new Book(nextId++, title, author);
		books.add(book);
		return book;
	}

	public List<Book> findAll() {
		return books;
	}

	/*
	 * Optional — "값이 있을 수도, 없을 수도 있음"을 표현하는 상자
	 *   찾았으면 Optional.of(book), 못 찾았으면 Optional.empty()
	 * null 을 돌려주는 것보다 실수(NullPointerException)를 줄일 수 있어요.
	 */
	public Optional<Book> findById(Long id) {
		return books.stream()
				.filter(book -> book.getId().equals(id))
				.findFirst();
	}

	public boolean deleteById(Long id) {
		return books.removeIf(book -> book.getId().equals(id));
	}
}
