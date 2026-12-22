package com.example.demo.redis;

import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.LongPredicate;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

/*
 * Redis 9장 실험 API — 재고 100개를 100명이 동시에 하나씩 가져가면 몇 개 남을까?
 *   POST /redis/stock/1/race?mode=unsafe   → 0 이 아닐 수 있어요 😱
 *   POST /redis/stock/1/race?mode=locked   → 0
 *   POST /redis/stock/1/race?mode=atomic   → 0
 */
@RestController
@RequestMapping("/redis/stock")
@Profile("redis")
@RequiredArgsConstructor
public class StockController {

	private final StockService stockService;

	@PostMapping("/{id}/race")
	public Map<String, Object> race(@PathVariable long id, @RequestParam String mode,
			@RequestParam(defaultValue = "100") int people) throws InterruptedException {
		stockService.reset(id, people);
		LongPredicate decrease = switch (mode) {
			case "unsafe" -> stockService::decreaseUnsafe;
			case "locked" -> stockService::decreaseLocked;
			case "atomic" -> stockService::decreaseAtomic;
			default -> throw new IllegalArgumentException("mode 는 unsafe, locked, atomic");
		};
		AtomicInteger success = new AtomicInteger();
		long start = System.nanoTime();
		try (ExecutorService pool = Executors.newFixedThreadPool(32)) {
			for (int i = 0; i < people; i++) {
				pool.submit(() -> {
					if (decrease.test(id)) {
						success.incrementAndGet();
					}
				});
			}
			pool.shutdown();
			pool.awaitTermination(30, TimeUnit.SECONDS);
		}
		long millis = (System.nanoTime() - start) / 1_000_000;
		return Map.of("mode", mode, "start", people, "success", success.get(),
				"left", stockService.get(id), "millis", millis);
	}
}
