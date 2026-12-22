package com.example.demo.homework.design;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.ArrayList;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("homework")
@DisplayName("시스템 설계와 면접 과제")
class DesignHomeworkGrader {

	@Test
	@DisplayName("1번: Base62")
	void base62() {
		assertThat(HwBase62.encode(0)).isEqualTo("0");
		assertThat(HwBase62.encode(61)).isEqualTo("Z");
		assertThat(HwBase62.encode(62)).isEqualTo("10");
		assertThat(HwBase62.encode(125)).isEqualTo("21");
		assertThat(HwBase62.encode(1_000_000)).isEqualTo("4c92");
		assertThat(HwBase62.decode("ZZZZZZZ")).isEqualTo(3_521_614_606_207L);
		for (long n : new long[] {1, 999, 123_456_789_012L, Long.MAX_VALUE}) {
			assertThat(HwBase62.decode(HwBase62.encode(n))).as("되돌리기 " + n).isEqualTo(n);
		}
		assertThatThrownBy(() -> HwBase62.encode(-1)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> HwBase62.decode("ab_c")).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("2번: LRU 캐시 (직접 만든 연결 목록)")
	void lru() {
		HwLruCache<String, Integer> cache = new HwLruCache<>(3);
		assertThat(cache.get("없음")).isNull();
		cache.put("A", 1);
		cache.put("B", 2);
		cache.put("C", 3);
		assertThat(cache.keys()).containsExactly("A", "B", "C");
		assertThat(cache.get("A")).isEqualTo(1);
		assertThat(cache.keys()).as("읽으면 최근으로").containsExactly("B", "C", "A");
		cache.put("D", 4);
		assertThat(cache.keys()).as("가장 오래 안 쓴 B 가 빠짐").containsExactly("C", "A", "D");
		assertThat(cache.get("B")).isNull();
		cache.put("C", 30);
		assertThat(cache.keys()).as("바꾸기도 최근으로, 개수는 그대로").containsExactly("A", "D", "C");
		assertThat(cache.get("C")).isEqualTo(30);

		HwLruCache<Integer, Integer> big = new HwLruCache<>(1000);
		long start = System.nanoTime();
		for (int i = 0; i < 200_000; i++) {
			big.put(i, i);
			big.get(i - 500);
		}
		assertThat(big.keys()).hasSize(1000);
		assertThat(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)).as("O(1) 이면 금방 끝나요").isLessThan(2000);
	}

	@Test
	@DisplayName("3번: 슬라이딩 윈도 처리율 제한")
	void slidingWindow() {
		AtomicLong now = new AtomicLong(0);
		HwSlidingWindowLimiter limiter = new HwSlidingWindowLimiter(3, 1000, now::get);
		StringBuilder r = new StringBuilder();
		for (long t : new long[] {0, 100, 200, 300, 999, 1000, 1050, 1100, 1150, 1200, 2500}) {
			now.set(t);
			r.append(limiter.tryAcquire() ? "O" : "X");
		}
		// t=0,100,200 허용 / 300,999 거절 / 1000 (0 빠짐) 허용 / 1050 거절 / 1100 (100 빠짐) 허용 / 1150 거절 / 1200 (200 빠짐) 허용 / 2500 허용
		assertThat(r.toString()).isEqualTo("OOOXXOXOXOO");
	}

	@Test
	@DisplayName("4번: 멱등 키 — 같은 키는 한 번만 실행 (동시에 와도)")
	void idempotency() throws Exception {
		HwIdempotencyStore store = new HwIdempotencyStore();
		AtomicInteger charged = new AtomicInteger();
		assertThat(store.process("pay-1", () -> "결제완료#" + charged.incrementAndGet())).isEqualTo("결제완료#1");
		assertThat(store.process("pay-1", () -> "결제완료#" + charged.incrementAndGet())).isEqualTo("결제완료#1");
		assertThat(charged.get()).isEqualTo(1);

		assertThatThrownBy(() -> store.process("pay-2", () -> { throw new IllegalStateException("카드사 오류"); }))
				.isInstanceOf(IllegalStateException.class);
		assertThat(store.process("pay-2", () -> "재시도 성공")).as("실패는 저장하지 않아요").isEqualTo("재시도 성공");

		AtomicInteger runs = new AtomicInteger();
		ExecutorService pool = Executors.newFixedThreadPool(20);
		CountDownLatch start = new CountDownLatch(1);
		List<Future<String>> results = new ArrayList<>();
		for (int i = 0; i < 20; i++) {
			results.add(pool.submit(() -> {
				start.await();
				return store.process("pay-3", () -> {
					runs.incrementAndGet();
					try {
						Thread.sleep(50);
					} catch (InterruptedException e) {
						Thread.currentThread().interrupt();
					}
					return "한 번만";
				});
			}));
		}
		start.countDown();
		for (Future<String> f : results) {
			assertThat(f.get(5, TimeUnit.SECONDS)).isEqualTo("한 번만");
		}
		pool.shutdown();
		assertThat(runs.get()).as("스레드 20개가 동시에 와도 실행은 1번").isEqualTo(1);
	}

	@Test
	@DisplayName("5번: 안정 해시 (가상 노드)")
	void hashRing() {
		HwHashRing empty = new HwHashRing(10);
		assertThatThrownBy(() -> empty.serverFor("x")).isInstanceOf(IllegalStateException.class);

		HwHashRing ring = new HwHashRing(100);
		ring.addServer("A");
		ring.addServer("B");
		ring.addServer("C");
		int keys = 20_000;
		Map<String, String> before = new HashMap<>();
		for (int i = 0; i < keys; i++) {
			before.put("k" + i, ring.serverFor("k" + i));
		}
		ring.addServer("D");
		int moved = 0;
		Map<String, Integer> load = new HashMap<>();
		for (int i = 0; i < keys; i++) {
			String s = ring.serverFor("k" + i);
			load.merge(s, 1, Integer::sum);
			if (!s.equals(before.get("k" + i))) {
				moved++;
				assertThat(s).as("옮겨간 키는 새 서버로만").isEqualTo("D");
			}
		}
		assertThat(moved).as("옮겨간 키 비율").isLessThan(keys * 35 / 100);
		assertThat(load).hasSize(4);
		load.values().forEach(n -> assertThat(n).as("서버별 몫").isBetween(keys * 15 / 100, keys * 35 / 100));

		ring.removeServer("D");
		for (int i = 0; i < keys; i++) {
			assertThat(ring.serverFor("k" + i)).as("D 를 빼면 원래대로").isEqualTo(before.get("k" + i));
		}
	}
}
