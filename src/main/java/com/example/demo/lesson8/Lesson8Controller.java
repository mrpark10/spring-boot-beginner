package com.example.demo.lesson8;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/*
 * ===== 8강: 진짜 DB 에 저장하는 책 API =====
 *
 * 5강 API 와 주소 모양이 똑같아요. 다른 점은 서버를 껐다 켜도... 
 * (H2 메모리 DB 라 사라지긴 해요 😅 AWS 의 MySQL(RDS)로 바꾸면 진짜로 남아요!)
 *
 *   POST   /lesson8/books              → 201
 *   GET    /lesson8/books              → 전체
 *   GET    /lesson8/books?keyword=자바  → 제목 검색
 *   GET    /lesson8/books/1            → 200 / 404
 *   PATCH  /lesson8/books/1            → 보낸 칸만 수정
 *   DELETE /lesson8/books/1            → 204
 *
 * 콘솔(Run 창)에 찍히는 SQL 을 꼭 같이 보세요!
 */
@RestController
@RequestMapping("/lesson8/books")
@RequiredArgsConstructor
public class Lesson8Controller {

	private final BookJpaService bookJpaService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public BookResponse create(@Valid @RequestBody BookRequest request) {
		return bookJpaService.create(request);
	}

	@GetMapping
	public List<BookResponse> findAll(@RequestParam(required = false) String keyword) {
		if (keyword != null && !keyword.isBlank()) {
			return bookJpaService.search(keyword);
		}
		return bookJpaService.findAll();
	}

	@GetMapping("/{id}")
	public BookResponse findById(@PathVariable Long id) {
		return bookJpaService.findById(id);
	}

	@PatchMapping("/{id}")
	public BookResponse patch(@PathVariable Long id, @Valid @RequestBody BookPatchRequest request) {
		return bookJpaService.patch(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		bookJpaService.delete(id);
	}
}
