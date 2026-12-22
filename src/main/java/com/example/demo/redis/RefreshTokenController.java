package com.example.demo.redis;

import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.redis.RefreshTokenService.Tokens;

import lombok.RequiredArgsConstructor;

/*
 * Redis 8장 실습용 API (실제로는 로그인 성공 시 issue, /auth/refresh 에서 rotate 를 불러요)
 *   POST   /redis/refresh-tokens/users/{email}     → 새 리프레시 토큰
 *   POST   /redis/refresh-tokens/rotate  {"refreshToken": "..."}  → 새 토큰 (옛 토큰은 폐기)
 *   GET    /redis/refresh-tokens/users/{email}     → 살아 있는 토큰 수
 *   DELETE /redis/refresh-tokens/users/{email}     → 모든 기기 로그아웃
 */
@RestController
@RequestMapping("/redis/refresh-tokens")
@Profile("redis")
@RequiredArgsConstructor
public class RefreshTokenController {

	private final RefreshTokenService refreshTokenService;

	public record RotateRequest(String refreshToken) {
	}

	@PostMapping("/users/{email}")
	public Tokens issue(@PathVariable String email) {
		return refreshTokenService.issue(email);
	}

	@PostMapping("/rotate")
	public Tokens rotate(@RequestBody RotateRequest request) {
		return refreshTokenService.rotate(request.refreshToken());
	}

	@GetMapping("/users/{email}")
	public Map<String, Object> active(@PathVariable String email) {
		return Map.of("email", email, "activeTokens", refreshTokenService.activeCount(email));
	}

	@DeleteMapping("/users/{email}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void revokeAll(@PathVariable String email) {
		refreshTokenService.revokeAll(email);
	}
}
