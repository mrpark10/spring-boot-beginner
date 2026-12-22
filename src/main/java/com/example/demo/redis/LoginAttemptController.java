package com.example.demo.redis;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.redis.LoginAttemptService.Status;

import lombok.RequiredArgsConstructor;

/*
 * Redis 7장 실습용 API (실제 서비스에서는 로그인 처리 안에서 LoginAttemptService 를 불러요)
 *   POST   /redis/login-attempts/{email}/fail   → 실패 1번 기록
 *   GET    /redis/login-attempts/{email}        → 지금 상태
 *   DELETE /redis/login-attempts/{email}        → 로그인 성공 → 기록 지우기
 */
@RestController
@RequestMapping("/redis/login-attempts")
@Profile("redis")
@RequiredArgsConstructor
public class LoginAttemptController {

	private final LoginAttemptService loginAttemptService;

	@PostMapping("/{email}/fail")
	public Status fail(@PathVariable String email) {
		return loginAttemptService.fail(email);
	}

	@GetMapping("/{email}")
	public Status status(@PathVariable String email) {
		return loginAttemptService.status(email);
	}

	@DeleteMapping("/{email}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void success(@PathVariable String email) {
		loginAttemptService.success(email);
	}
}
