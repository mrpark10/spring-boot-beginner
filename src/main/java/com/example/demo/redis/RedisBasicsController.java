package com.example.demo.redis;

import java.time.Duration;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import lombok.RequiredArgsConstructor;

/*
 * ===== Redis 4장: 스프링에서 Redis 쓰기 — StringRedisTemplate =====
 *
 *   PUT /redis/kv/greeting?value=안녕&ttlSeconds=30   → SET greeting "안녕" EX 30
 *   GET /redis/kv/greeting                             → GET greeting + TTL greeting
 *
 * StringRedisTemplate = 키도 값도 "글자" 로 다루는 도구 (redis-cli 에서 보이는 그대로라 공부하기 좋아요)
 *   opsForValue() → String,  opsForHash() → Hash,  opsForList() → List,
 *   opsForSet() → Set,       opsForZSet() → Sorted Set   (3장의 자료구조들)
 */
@RestController
@RequestMapping("/redis/kv")
@Profile("redis")
@RequiredArgsConstructor
public class RedisBasicsController {

	private final StringRedisTemplate redis;

	@PutMapping("/{key}")
	public Map<String, Object> put(@PathVariable String key, @RequestParam String value,
			@RequestParam(required = false) Long ttlSeconds) {
		if (ttlSeconds == null) {
			redis.opsForValue().set(key, value);                                   // SET key value
		} else {
			redis.opsForValue().set(key, value, Duration.ofSeconds(ttlSeconds));   // SET key value EX 30
		}
		return Map.of("key", key, "saved", true);
	}

	@GetMapping("/{key}")
	public Map<String, Object> get(@PathVariable String key) {
		String value = redis.opsForValue().get(key);                               // GET key
		if (value == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, key + " 은(는) 없거나 만료됐어요");
		}
		Long ttl = redis.getExpire(key);                                           // TTL key (-1 = 만료 없음)
		return Map.of("key", key, "value", value, "ttlSeconds", ttl == null ? -1 : ttl);
	}
}
