package com.example.demo.lesson5;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/*
 * ===== Service: 비즈니스 로직 담당 =====
 *
 * "규칙"을 처리하는 계층입니다.
 *   - 제목이 비어있으면 안 된다
 *   - 없는 책을 찾으면 에러를 낸다
 * 같은 판단은 전부 여기서 합니다.
 *
 * @Service : "이건 서비스야" 라고 스프링에 등록하는 표시
 *
 * ★ 의존성 주입 (DI, Dependency Injection) ★
 *   Service 는 Repository 가 필요합니다.
 *   그런데 new BookRepository() 를 직접 하지 않아요!
 *
 *   final 필드 + @RequiredArgsConstructor (Lombok) 를 쓰면
 *   → 생성자가 자동으로 만들어지고
 *   → 스프링이 이미 만들어둔 BookRepository 를 알아서 넣어줍니다.
 *
 *   이렇게 하면 모든 곳에서 "같은 저장소 하나"를 공유하게 됩니다.
 *   (각자 new 를 하면 저장소가 여러 개 생겨서 데이터가 따로 놀아요)
 */
@Service
@RequiredArgsConstructor
public class BookService {

	private final BookRepository bookRepository;

	public Book create(BookRequest request) {
		// 규칙: 제목은 비어있으면 안 됨 → 400 에러
		if (request.title() == null || request.title().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제목은 필수입니다.");
		}
		return bookRepository.save(request.title(), request.author());
	}

	public List<Book> findAll() {
		return bookRepository.findAll();
	}

	public Book findById(Long id) {
		// 찾으면 그 책을, 없으면 404 에러를 던짐
		// 예외(throw)를 던지면 스프링이 알아서 해당 상태코드로 응답해줍니다.
		return bookRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "책을 찾을 수 없습니다."));
	}

	public Book patch(Long id, BookPatchRequest request) {
		Book book = findById(id);  // 없으면 여기서 404

		// 규칙: 제목을 보냈다면 빈칸이면 안 됨 (안 보낸 건 OK)
		if (request.title() != null) {
			if (request.title().isBlank()) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "제목은 빈칸일 수 없습니다.");
			}
			book.setTitle(request.title());
		}
		if (request.author() != null) {
			book.setAuthor(request.author());
		}
		return book;
	}

	public void delete(Long id) {
		if (!bookRepository.deleteById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "책을 찾을 수 없습니다.");
		}
	}
}
