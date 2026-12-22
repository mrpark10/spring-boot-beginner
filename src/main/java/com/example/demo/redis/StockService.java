package com.example.demo.redis;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/*
 * ===== Redis 9장: 동시에 100명이 줄이면? — 경쟁 조건과 3가지 해결 =====
 *
 *   stock:{id} = 남은 수량 (선착순 쿠폰, 한정판 재고처럼 Redis 에서 빠르게 세는 숫자)
 *
 *   ① decreaseUnsafe : GET → (자바에서 -1) → SET     ❌ 둘이 동시에 GET 하면 둘 다 같은 숫자를 SET → 하나가 사라짐
 *   ② decreaseLocked : 분산 락(SET lock NX PX) 을 잡은 한 명만 ①을 하기   ⭕ 서버가 여러 대여도 OK
 *   ③ decreaseAtomic : Lua 스크립트로 "확인 + 감소" 를 Redis 안에서 한 번에  ⭕ 가장 빠르고 간단
 *
 * (데이터베이스 11장의 "100명 동시 대출" 실험을 Redis 로 다시 해 보는 거예요)
 */
@Service
@Profile("redis")
@RequiredArgsConstructor
public class StockService {

	private final StringRedisTemplate redis;

	/* "남은 게 1 이상이면 1 줄이고 남은 수를, 아니면 -1" 을 Redis 안에서 한 번에 */
	private static final DefaultRedisScript<Long> DECREASE_IF_POSITIVE = new DefaultRedisScript<>("""
			local stock = tonumber(redis.call('GET', KEYS[1]) or '0')
			if stock <= 0 then
			  return -1
			end
			return redis.call('DECR', KEYS[1])
			""", Long.class);

	/* 락은 "내가 건 락" 만 풀어야 해요 (남의 락을 지우지 않게 값 비교 후 삭제) */
	private static final DefaultRedisScript<Long> UNLOCK = new DefaultRedisScript<>("""
			if redis.call('GET', KEYS[1]) == ARGV[1] then
			  return redis.call('DEL', KEYS[1])
			end
			return 0
			""", Long.class);

	private String key(long id) {
		return "stock:" + id;
	}

	public void reset(long id, int count) {
		redis.opsForValue().set(key(id), String.valueOf(count));
	}

	public int get(long id) {
		String value = redis.opsForValue().get(key(id));
		return value == null ? 0 : Integer.parseInt(value);
	}

	/* ① 위험한 방법 */
	public boolean decreaseUnsafe(long id) {
		int stock = get(id);                                        // GET
		if (stock <= 0) {
			return false;
		}
		redis.opsForValue().set(key(id), String.valueOf(stock - 1)); // SET  ← 그 사이 누가 바꿨을 수도!
		return true;
	}

	/* ② 분산 락 */
	public boolean decreaseLocked(long id) {
		String lockKey = "lock:" + key(id);
		String myToken = UUID.randomUUID().toString();
		for (int i = 0; i < 500; i++) {                              // 최대 약 5초 기다리기
			Boolean acquired = redis.opsForValue()
					.setIfAbsent(lockKey, myToken, Duration.ofSeconds(3)); // SET lock 값 NX PX 3000
			if (Boolean.TRUE.equals(acquired)) {
				try {
					return decreaseUnsafe(id);                          // 락 안에서는 한 명만 → 안전
				} finally {
					redis.execute(UNLOCK, List.of(lockKey), myToken);
				}
			}
			sleep(10);
		}
		throw new IllegalStateException("락을 못 잡았어요");
	}

	/* ③ 원자적 Lua */
	public boolean decreaseAtomic(long id) {
		Long left = redis.execute(DECREASE_IF_POSITIVE, List.of(key(id)));
		return left != null && left >= 0;
	}

	private static void sleep(long millis) {
		try {
			Thread.sleep(millis);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
