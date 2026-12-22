package com.example.demo.homework.redis;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.example.demo.homework.redis.RedisHomework.CouponResult;

@Tag("homework")
@DisplayName("Redis 과제")
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@ActiveProfiles("redis")
class RedisHomeworkGrader {

	@Container
	@ServiceConnection(name = "redis")
	static GenericContainer<?> redisContainer = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

	@Autowired
	RedisHomework homework;
	@Autowired
	HwBookTitleService titleService;
	@Autowired
	StringRedisTemplate redis;

	@BeforeEach
	void clean() {
		redis.getConnectionFactory().getConnection().serverCommands().flushAll();
	}

	@Test
	@DisplayName("1번: 조회수")
	void views() {
		assertThat(homework.views(7)).isZero();
		assertThat(homework.increaseViews(7)).isEqualTo(1);
		assertThat(homework.increaseViews(7)).isEqualTo(2);
		assertThat(homework.views(7)).isEqualTo(2);
		assertThat(redis.opsForValue().get("views:book:7")).as("키 이름 views:book:7").isEqualTo("2");
	}

	@Test
	@DisplayName("2번: 최근 검색어 (중복 없이 최신순, 최대 5개)")
	void recentSearches() {
		homework.addSearch("u1", "자바");
		homework.addSearch("u1", "스프링");
		homework.addSearch("u1", "자바");
		assertThat(homework.recentSearches("u1")).containsExactly("자바", "스프링");
		for (String k : List.of("a", "b", "c", "d", "e")) {
			homework.addSearch("u1", k);
		}
		assertThat(homework.recentSearches("u1")).containsExactly("e", "d", "c", "b", "a");
		assertThat(homework.recentSearches("nobody")).isEmpty();
	}

	@Test
	@DisplayName("3번: 오늘의 방문자 (중복 제거 + TTL 2일)")
	void visitors() {
		homework.visit("2026-12-21", "철수");
		homework.visit("2026-12-21", "영희");
		homework.visit("2026-12-21", "철수");
		assertThat(homework.visitorCount("2026-12-21")).isEqualTo(2);
		assertThat(homework.visitorCount("2026-12-22")).isZero();
		Long ttl = redis.getExpire("visitors:2026-12-21");
		assertThat(ttl).as("TTL (초)").isBetween(2L * 24 * 3600 - 10, 2L * 24 * 3600);
	}

	@Test
	@DisplayName("4번: 선착순 쿠폰 — 200명 동시에, 정확히 100장")
	void coupon() throws Exception {
		assertThat(homework.issueCoupon(1, "first", 100)).isEqualTo(CouponResult.SUCCESS);
		assertThat(homework.issueCoupon(1, "first", 100)).isEqualTo(CouponResult.ALREADY_ISSUED);

		Map<CouponResult, AtomicInteger> counts = new ConcurrentHashMap<>();
		try (ExecutorService pool = Executors.newFixedThreadPool(32)) {
			for (int i = 0; i < 200; i++) {
				String user = "user" + i;
				pool.submit(() -> counts.computeIfAbsent(homework.issueCoupon(2, user, 100), k -> new AtomicInteger())
						.incrementAndGet());
			}
			pool.shutdown();
			assertThat(pool.awaitTermination(30, TimeUnit.SECONDS)).isTrue();
		}
		assertThat(counts.getOrDefault(CouponResult.SUCCESS, new AtomicInteger()).get()).as("SUCCESS 수").isEqualTo(100);
		assertThat(counts.getOrDefault(CouponResult.SOLD_OUT, new AtomicInteger()).get()).as("SOLD_OUT 수").isEqualTo(100);
		assertThat(homework.issueCoupon(2, "user0", 100)).as("이미 받은 사람").isIn(CouponResult.ALREADY_ISSUED, CouponResult.SOLD_OUT);
	}

	@Test
	@DisplayName("5번: @Cacheable / @CacheEvict")
	void cacheable() {
		titleService.resetDbHits();
		assertThat(titleService.title(4L)).isEqualTo("AWS 시작하기");
		assertThat(titleService.title(4L)).isEqualTo("AWS 시작하기");
		assertThat(titleService.dbHits()).as("두 번 불러도 DB 는 1번 (캐시)").isEqualTo(1);

		titleService.rename(4L, "AWS 처음 시작하기");
		assertThat(titleService.title(4L)).as("이름을 바꾸면 캐시가 지워져서 새 값").isEqualTo("AWS 처음 시작하기");
		assertThat(titleService.dbHits()).isEqualTo(2);
		titleService.rename(4L, "AWS 시작하기");
	}
}
