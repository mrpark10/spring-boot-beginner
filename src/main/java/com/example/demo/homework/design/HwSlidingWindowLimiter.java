package com.example.demo.homework.design;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.LongSupplier;

/*
 * 시스템 설계와 면접 과제 3번 (5장) — 슬라이딩 윈도 로그 방식 처리율 제한
 *
 *  "최근 windowMillis 동안 limit 번까지" 허용
 *  - tryAcquire(): 허용하면 true (그 시각을 기록), 아니면 false (기록하지 않음)
 *  - 지금 - 기록 >= windowMillis 인 오래된 기록은 버려요 (딱 windowMillis 전 기록은 창 밖)
 *  - 시계는 clock 으로 (채점기가 시간을 마음대로 움직여요)
 *  예) limit 3, window 1000ms:  t=0 ✅ t=100 ✅ t=200 ✅ t=300 ❌ t=1000 ✅ (t=0 이 빠졌으니까)
 */
public class HwSlidingWindowLimiter {

	private final int limit;
	private final long windowMillis;
	private final LongSupplier clock;
	private final Deque<Long> log = new ArrayDeque<>();

	public HwSlidingWindowLimiter(int limit, long windowMillis, LongSupplier clock) {
		this.limit = limit;
		this.windowMillis = windowMillis;
		this.clock = clock;
	}

	public synchronized boolean tryAcquire() {
		throw new UnsupportedOperationException("TODO 3번");
	}
}
