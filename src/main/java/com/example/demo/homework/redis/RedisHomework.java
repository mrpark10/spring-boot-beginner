package com.example.demo.homework.redis;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

/*
 * ===== Redis와 캐싱 과제 (1~4번) =====  (Redis와캐싱/ 각 장 연습문제)
 *
 * StringRedisTemplate(redis) 로 각 메서드를 채우세요. throw new UnsupportedOperationException 줄은 지우고!
 * 5번은 HwBookTitleService.java 에 있어요.
 *
 * ▶ 채점: ./gradlew homework -Phw=redis    (도커가 켜져 있어야 해요 — 채점기가 진짜 Redis 를 띄워요)
 *
 * 6번. (글로 답하기) 캐시를 쓰면 생기는 가장 큰 문제 하나와, 그걸 줄이는 방법 두 가지는?
 *      답:
 */
@Service
@Profile("redis")
@RequiredArgsConstructor
public class RedisHomework {

	private final StringRedisTemplate redis;

	/**
	 * 1번 (3·10장) 조회수 — 키 views:book:{bookId} 를 1 올리고 올린 뒤의 값을 돌려주기
	 *   (힌트: opsForValue().increment)
	 */
	public long increaseViews(long bookId) {
		throw new UnsupportedOperationException("TODO 1번");
	}

	/** 1번 — 조회수 읽기 (없으면 0) */
	public long views(long bookId) {
		throw new UnsupportedOperationException("TODO 1번");
	}

	/**
	 * 2번 (3장 List) 최근 검색어 — 키 recent:{userId}
	 *   - 새 검색어가 맨 앞에 와요
	 *   - 같은 검색어를 또 검색하면 중복 없이 맨 앞으로 옮겨요
	 *   - 최대 5개만 남겨요
	 *   예) 자바 → 스프링 → 자바 를 검색하면 recentSearches = [자바, 스프링]
	 *   (힌트: opsForList().remove(key, 0, 값) → leftPush → trim(key, 0, 4))
	 */
	public void addSearch(String userId, String keyword) {
		throw new UnsupportedOperationException("TODO 2번");
	}

	/** 2번 — 최근 검색어 (최신순) */
	public List<String> recentSearches(String userId) {
		throw new UnsupportedOperationException("TODO 2번");
	}

	/**
	 * 3번 (3장 Set) 오늘의 방문자 수 — 키 visitors:{date} (예: visitors:2026-12-21)
	 *   - 같은 사람이 여러 번 와도 1명으로
	 *   - 키는 2일 뒤 자동으로 사라지게 (TTL 2일)
	 *   (힌트: opsForSet().add, size, redis.expire)
	 */
	public void visit(String date, String userId) {
		throw new UnsupportedOperationException("TODO 3번");
	}

	/** 3번 — 그날 방문자 수 */
	public long visitorCount(String date) {
		throw new UnsupportedOperationException("TODO 3번");
	}

	/** 4번 결과 */
	public enum CouponResult { SUCCESS, ALREADY_ISSUED, SOLD_OUT }

	/**
	 * 4번 (9장) 선착순 쿠폰 — 쿠폰마다 limit 장, 한 사람당 1장
	 *   - 이미 받은 사람이면 ALREADY_ISSUED
	 *   - limit 장이 다 나갔으면 SOLD_OUT
	 *   - 아니면 발급하고 SUCCESS
	 *   ⚠️ 동시에 200명이 눌러도 SUCCESS 는 정확히 limit 번만! (채점기가 200명을 동시에 보내요)
	 *   (힌트: 받은 사람은 Set coupon:{id}:users 에. SADD 결과가 0 이면 이미 받은 사람.
	 *          장수는 INCR coupon:{id}:count 결과가 limit 보다 크면 매진 → 이때는 SREM 으로 되돌리기.
	 *          INCR 와 SADD 는 각각 원자적이라 락 없이도 정확해요. Lua 로 한 번에 해도 좋아요)
	 */
	public CouponResult issueCoupon(long couponId, String userId, int limit) {
		throw new UnsupportedOperationException("TODO 4번");
	}
}
