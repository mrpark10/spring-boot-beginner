package com.example.demo.lesson5;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/*
 * ===== 5강: 계층 나누기 (Controller → Service → Repository) =====
 *
 * 4강은 Controller 하나에 모든 걸 다 넣었죠. 기능이 많아지면 금방 엉망이 됩니다.
 * 그래서 실무에선 역할별로 3개로 나눕니다.
 *
 *   [클라이언트]
 *       ↓ 요청
 *   Controller  — 요청 받고 응답 돌려주기만 (창구 직원)
 *       ↓
 *   Service     — 규칙 검사, 로직 처리     (실무 담당자)
 *       ↓
 *   Repository  — 데이터 저장/조회         (창고 관리인)
 *
 * 비교해보세요: 아래 Controller 메서드들은 전부 한 줄입니다.
 * 판단은 Service 가, 저장은 Repository 가 하니까요.
 */
@RestController
@RequestMapping("/lesson5/books")
@RequiredArgsConstructor  // BookService 를 스프링이 넣어줌 (BookService 설명 참고)
public class BookController {

	private final BookService bookService;

	// POST /lesson5/books  → 201 Created
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public Book create(@RequestBody BookRequest request) {
		return bookService.create(request);
	}

	// GET /lesson5/books
	@GetMapping
	public List<Book> findAll() {
		return bookService.findAll();
	}

	// GET /lesson5/books/1  → 없으면 404 (Service 에서 처리)
	@GetMapping("/{id}")
	public Book findById(@PathVariable Long id) {
		return bookService.findById(id);
	}

	// PATCH /lesson5/books/1  → 보낸 칸만 수정
	@PatchMapping("/{id}")
	public Book patch(@PathVariable Long id, @RequestBody BookPatchRequest request) {
		return bookService.patch(id, request);
	}

	// DELETE /lesson5/books/1  → 204 No Content
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable Long id) {
		bookService.delete(id);
	}
}
