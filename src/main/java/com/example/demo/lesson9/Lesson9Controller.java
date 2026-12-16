package com.example.demo.lesson9;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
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
 * ===== 9강: 도서관 대출 API =====
 *
 *   POST /lesson9/members                 회원 가입        → 201 / 409(이메일 중복)
 *   GET  /lesson9/members/{id}/loans      그 회원의 대출 목록
 *   POST /lesson9/loans                   빌리기           → 201 / 404 / 409(재고 없음, 3권 초과)
 *   POST /lesson9/loans/{id}/return       반납하기         → 200 / 409(이미 반납)
 *   GET  /lesson9/loans                   전체 대출 (join fetch: SQL 1번)
 *   GET  /lesson9/loans?slow=true         전체 대출 (N+1: SQL 여러 번) ← 콘솔 비교!
 *   GET  /lesson9/loans/overdue           연체 목록
 */
@RestController
@RequestMapping("/lesson9")
@RequiredArgsConstructor
public class Lesson9Controller {

	private final LibraryService libraryService;

	@PostMapping("/members")
	@ResponseStatus(HttpStatus.CREATED)
	public MemberResponse join(@Valid @RequestBody MemberRequest request) {
		return libraryService.join(request);
	}

	@GetMapping("/members/{id}/loans")
	public List<LoanResponse> loansOf(@PathVariable Long id) {
		return libraryService.findByMember(id);
	}

	@PostMapping("/loans")
	@ResponseStatus(HttpStatus.CREATED)
	public LoanResponse borrow(@Valid @RequestBody LoanRequest request) {
		return libraryService.borrow(request);
	}

	@PostMapping("/loans/{id}/return")
	public LoanResponse giveBack(@PathVariable Long id) {
		return libraryService.giveBack(id);
	}

	@GetMapping("/loans")
	public List<LoanResponse> findAll(@RequestParam(defaultValue = "false") boolean slow) {
		return libraryService.findAll(slow);
	}

	@GetMapping("/loans/overdue")
	public List<LoanResponse> overdue() {
		return libraryService.findOverdue();
	}
}
