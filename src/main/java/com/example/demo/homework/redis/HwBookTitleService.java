package com.example.demo.homework.redis;

import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.lesson8.BookJpaRepository;

import lombok.RequiredArgsConstructor;

/*
 * ===== Redis와 캐싱 과제 5번 (5장) — @Cacheable / @CacheEvict 붙이기 =====
 *
 *   ① title(id) 에 캐시 "hwBookTitle" 을 붙여서 두 번째부터는 DB 를 안 보게 (key 는 id)
 *   ② rename(id, newTitle) 을 부르면 그 책의 캐시를 지우게
 *   dbHits() 는 채점기가 "DB 를 몇 번 봤나" 세는 숫자예요. 그대로 두세요.
 *   (필드를 public 으로 두지 않고 메서드로 꺼내는 이유: 캐시를 붙이면 스프링이 이 클래스를 감싼 "프록시" 를
 *    대신 넣어 주는데, 프록시의 필드는 비어 있어요. 메서드는 진짜 객체로 전달돼요 — Redis 5장)
 *   (캐시 설정은 RedisCacheConfig 에 이미 있어요. 새 캐시 이름은 기본 설정(TTL 5분)을 써요)
 */
@Service
@Profile("redis")
@RequiredArgsConstructor
public class HwBookTitleService {

	private final AtomicInteger dbHits = new AtomicInteger();

	private final BookJpaRepository bookJpaRepository;

	// TODO ① 스티커
	@Transactional(readOnly = true)
	public String title(Long id) {
		dbHits.incrementAndGet();
		return bookJpaRepository.findById(id).map(b -> b.getTitle()).orElse("(없음)");
	}

	public int dbHits() {
		return dbHits.get();
	}

	public void resetDbHits() {
		dbHits.set(0);
	}

	// TODO ② 스티커
	@Transactional
	public void rename(Long id, String newTitle) {
		bookJpaRepository.findById(id).ifPresent(b -> b.changeInfo(newTitle, null, null));
	}
}
