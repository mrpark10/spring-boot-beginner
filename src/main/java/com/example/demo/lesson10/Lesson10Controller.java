package com.example.demo.lesson10;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;
import com.example.demo.lesson8.BookResponse;

import lombok.RequiredArgsConstructor;

/*
 * ===== 10강: 페이징 · 정렬 · 검색 =====
 *
 * 책이 10만 권인데 GET /books 로 전부 보내면? 서버도, 휴대폰도 뻗어요 🥵
 * → "한 번에 10권씩, 몇 쪽" 으로 잘라서 보내요 = 페이징
 *
 *   GET /lesson10/books?page=0&size=3                    → 첫 쪽(0부터 시작!) 3권
 *   GET /lesson10/books?page=1&size=3&sort=price&dir=desc → 둘째 쪽, 비싼 순
 *   GET /lesson10/books?keyword=자바                     → 제목 또는 저자에 '자바'
 *   GET /lesson10/books/cheap?max=25000                  → 쿼리 메서드 + 정렬
 *
 * 실제로 나가는 SQL (콘솔 확인):
 *   SELECT ... FROM books WHERE title LIKE ? OR author LIKE ? ORDER BY price DESC LIMIT 3 OFFSET 3
 *   SELECT COUNT(*) FROM books WHERE ...   ← 전체 개수 (totalPages 계산용)
 *
 * (Controller 가 Repository 를 바로 부르는 건 "보여 주기용" 으로 짧게 쓴 거예요.
 *  실무에서는 8강처럼 Service 를 거쳐요.)
 */
@RestController
@RequestMapping("/lesson10/books")
@RequiredArgsConstructor
public class Lesson10Controller {

	// 아무 칸으로나 정렬하게 두면 위험해요 (없는 칸 → 500 에러). 허용 목록을 둬요.
	private static final Set<String> SORTABLE = Set.of("id", "title", "price", "stock");
	private static final int MAX_SIZE = 50;

	private final BookJpaRepository bookJpaRepository;

	@GetMapping
	public PageResponse<BookResponse> search(
			@RequestParam(defaultValue = "") String keyword,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size,
			@RequestParam(defaultValue = "id") String sort,
			@RequestParam(defaultValue = "asc") String dir) {

		if (!SORTABLE.contains(sort)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "정렬할 수 있는 칸: " + SORTABLE);
		}
		if (page < 0 || size < 1 || size > MAX_SIZE) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page 는 0 이상, size 는 1~" + MAX_SIZE);
		}

		Sort.Direction direction = dir.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;
		Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));

		Page<Book> result = bookJpaRepository.findByTitleContainingOrAuthorContaining(keyword, keyword, pageable);
		return PageResponse.of(result, BookResponse::from);
	}

	@GetMapping("/cheap")
	public List<BookResponse> cheap(@RequestParam int max) {
		return bookJpaRepository.findByPriceLessThanEqualOrderByPriceAsc(max).stream()
				.map(BookResponse::from)
				.toList();
	}
}
