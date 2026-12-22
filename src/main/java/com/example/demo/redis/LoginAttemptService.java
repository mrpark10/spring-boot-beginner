package com.example.demo.redis;

import java.time.Duration;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/*
 * ===== Redis 7장: 로그인 실패 5번이면 10분 잠금 =====
 *
 * 비밀번호 무차별 대입(시큐리티 12장)을 막는 가장 흔한 방법이에요.
 *   실패할 때마다  INCR login:fail:{이메일}  + (처음이면) EXPIRE 600
 *   5번 이상이면 잠김. 10분 지나면 키가 사라져서 자동으로 풀려요.
 *   성공하면 DEL 로 기록 지우기
 */
@Service
@Profile("redis")
@RequiredArgsConstructor
public class LoginAttemptService {

	static final int MAX_FAILS = 5;
	static final Duration LOCK_TIME = Duration.ofMinutes(10);

	private final StringRedisTemplate redis;

	public record Status(String email, long fails, boolean locked, long retryAfterSeconds) {
	}

	private String key(String email) {
		return "login:fail:" + email.toLowerCase();
	}

	public Status fail(String email) {
		Long fails = redis.opsForValue().increment(key(email));
		if (fails != null && fails == 1) {
			redis.expire(key(email), LOCK_TIME);
		}
		return status(email);
	}

	public Status status(String email) {
		String value = redis.opsForValue().get(key(email));
		long fails = value == null ? 0 : Long.parseLong(value);
		boolean locked = fails >= MAX_FAILS;
		Long ttl = redis.getExpire(key(email));
		return new Status(email, fails, locked, locked && ttl != null ? ttl : 0);
	}

	public void success(String email) {
		redis.delete(key(email));
	}
}
