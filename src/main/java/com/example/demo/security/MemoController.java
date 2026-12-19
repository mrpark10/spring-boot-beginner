package com.example.demo.security;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.security.MemoService.MemoResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;

/*
 * ===== 시큐리티 8장: 내 메모 API =====
 *
 *   GET    /security/memos       → 내 메모만
 *   POST   /security/memos       {"content": "..."}  → 201
 *   DELETE /security/memos/{id}  → 내 것이면 204, 남의 것이면 403 (관리자는 OK)
 *
 * ⚠️ 주인을 요청 JSON 으로 받지 않아요! {"owner": "영희"} 처럼 거짓말할 수 있으니까요.
 *    주인은 항상 "로그인한 사람(authentication.getName())" 으로 정해요.
 */
@RestController
@RequestMapping("/security/memos")
@RequiredArgsConstructor
public class MemoController {

	private final MemoService memoService;

	public record MemoRequest(@NotBlank @Size(max = 500) String content) {
	}

	@GetMapping
	public List<MemoResponse> mine(Authentication authentication) {
		return memoService.findMine(authentication.getName());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public MemoResponse create(Authentication authentication, @Valid @RequestBody MemoRequest request) {
		return memoService.create(authentication.getName(), request.content());
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(Authentication authentication, @PathVariable Long id) {
		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
		memoService.delete(authentication.getName(), isAdmin, id);
	}
}
