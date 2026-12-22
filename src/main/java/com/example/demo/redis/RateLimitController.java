package com.example.demo.redis;

import java.time.Duration;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

/*
 * ===== Redis 7장: 요청 횟수 제한 (Rate Limiting) — 고정 창(fixed window) =====
 *
 *   GET /redis/limited  → 10초에 5번까지 200, 그다음은 429 Too Many Requests
 *
 *   키: rate:{IP}:{10초 단위 창 번호}
 *   INCR 키           → 1, 2, 3 ... (Redis 는 한 번에 한 명령씩 처리해서 동시에 와도 숫자가 안 꼬여요)
 *   처음(1)일 때 EXPIRE 키 10  → 창이 끝나면 자동으로 사라짐
 *
 * 서버가 여러 대여도 Redis 하나를 같이 보니까 "전체 합계" 로 제한돼요.
 * (서버 메모리로 세면 서버마다 따로 세서 5대면 25번까지 통과해 버려요)
 */
@RestController
@RequestMapping("/redis/limited")
@Profile("redis")
@RequiredArgsConstructor
public class RateLimitController {

	static final int LIMIT = 5;
	static final int WINDOW_SECONDS = 10;

	private final StringRedisTemplate redis;

	@GetMapping
	public ResponseEntity<Map<String, Object>> limited(HttpServletRequest request) {
		long window = System.currentTimeMillis() / 1000 / WINDOW_SECONDS;
		String key = "rate:" + request.getRemoteAddr() + ":" + window;

		Long count = redis.opsForValue().increment(key);                      // INCR
		if (count != null && count == 1) {
			redis.expire(key, Duration.ofSeconds(WINDOW_SECONDS));              // 첫 요청에만 만료 시간
		}
		if (count != null && count > LIMIT) {
			return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
					.header("Retry-After", String.valueOf(WINDOW_SECONDS))
					.body(Map.of("code", "TOO_MANY_REQUESTS", "message", WINDOW_SECONDS + "초에 " + LIMIT + "번까지만 돼요"));
		}
		return ResponseEntity.ok(Map.of("count", count, "limit", LIMIT));
	}
}
