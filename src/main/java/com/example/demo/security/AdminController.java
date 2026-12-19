package com.example.demo.security;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

/*
 * ===== 시큐리티 6장: 관리자 전용 API =====
 *
 *   GET   /security/admin/users             → 전체 계정 (ADMIN 만, USER 는 403)
 *   PATCH /security/admin/users/{id}/role   {"role": "ADMIN"}  → 역할 바꾸기
 *
 * 잠금이 두 겹이에요: ① SecurityConfig 의 주소 규칙 ② AccountService 의 @PreAuthorize
 */
@RestController
@RequestMapping("/security/admin")
@RequiredArgsConstructor
public class AdminController {

	private final AccountService accountService;

	public record RoleRequest(@NotNull Role role) {
	}

	@GetMapping("/users")
	public List<UserResponse> users() {
		return accountService.findAll();
	}

	@PatchMapping("/users/{id}/role")
	public UserResponse changeRole(@PathVariable Long id, @Valid @RequestBody RoleRequest request) {
		return accountService.changeRole(id, request.role());
	}
}
