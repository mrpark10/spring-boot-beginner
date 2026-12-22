package com.example.demo.design;

import java.util.function.LongSupplier;

/**
 * ===== 시스템 설계 5장: 처리율 제한 — 토큰 버킷 =====
 *
 * 버킷에 토큰이 최대 capacity 개. 1초에 refillPerSecond 개씩 다시 채워져요.
 * 요청 하나 = 토큰 하나. 토큰이 없으면 거절 (429).
 *  - 평소엔 초당 refill 개까지
 *  - 잠깐 몰리면 쌓아 둔 capacity 개까지 한꺼번에 허용 (버스트)
 * (Redis 과정 7장의 "고정 창 INCR" 과 비교해 보세요)
 */
public class TokenBucket {

	private final long capacity;
	private final double refillPerNano;
	private final LongSupplier nanoClock;
	private double tokens;
	private long lastRefill;

	public TokenBucket(long capacity, double refillPerSecond) {
		this(capacity, refillPerSecond, System::nanoTime);
	}

	public TokenBucket(long capacity, double refillPerSecond, LongSupplier nanoClock) {
		this.capacity = capacity;
		this.refillPerNano = refillPerSecond / 1_000_000_000.0;
		this.nanoClock = nanoClock;
		this.tokens = capacity;                       // 처음엔 가득
		this.lastRefill = nanoClock.getAsLong();
	}

	public synchronized boolean tryConsume() {
		refill();
		if (tokens >= 1) {
			tokens -= 1;
			return true;
		}
		return false;
	}

	public synchronized double available() {
		refill();
		return tokens;
	}

	private void refill() {
		long now = nanoClock.getAsLong();
		tokens = Math.min(capacity, tokens + (now - lastRefill) * refillPerNano);   // 지난 시간만큼 채우기 (최대 capacity)
		lastRefill = now;
	}
}
