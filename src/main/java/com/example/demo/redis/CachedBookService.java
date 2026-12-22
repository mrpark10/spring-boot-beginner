package com.example.demo.redis;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.lesson8.Book;
import com.example.demo.lesson8.BookJpaRepository;
import com.example.demo.lesson8.BookResponse;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/*
 * ===== Redis 5장: @Cacheable — 한 번 찾은 결과는 Redis 에서 =====
 *
 *   @Cacheable("book")      : 캐시에 있으면 메서드를 "실행하지 않고" 캐시 값을 돌려줘요 (hit)
 *                             없으면 실행하고 결과를 캐시에 넣어요 (miss)
 *   @CacheEvict             : 데이터가 바뀌면 캐시를 지워요 (안 지우면 옛날 값을 계속 보여 줘요!)
 *
 * 차이를 눈으로 보려고 DB 조회에 0.3초 "느린 DB 흉내" 를 넣었어요. (실제 코드엔 넣지 마세요 😅)
 */
@Slf4j
@Service
@Profile("redis")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CachedBookService {

	static final long SLOW_DB_MILLIS = 300;

	private final BookJpaRepository bookJpaRepository;

	@Cacheable(cacheNames = "book", key = "#id")
	public BookResponse getBook(Long id) {
		log.info("🐢 캐시에 없어서 DB 조회: book {}", id);     // 이 로그가 찍히면 miss
		slowDatabase();
		Book book = bookJpaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, id + "번 책이 없어요"));
		return BookResponse.from(book);
	}

	@Cacheable(cacheNames = "cheapBooks", key = "#max")
	public List<BookResponse> cheapBooks(int max) {
		log.info("🐢 캐시에 없어서 DB 조회: cheapBooks {}", max);
		slowDatabase();
		return bookJpaRepository.findByPriceLessThanEqualOrderByPriceAsc(max).stream()
				.map(BookResponse::from)
				.toList();
	}

	/* 가격이 바뀌면: 그 책 캐시 + 가격 목록 캐시를 전부 지워요 */
	@Transactional
	@Caching(evict = {
			@CacheEvict(cacheNames = "book", key = "#id"),
			@CacheEvict(cacheNames = "cheapBooks", allEntries = true)
	})
	public BookResponse changePrice(Long id, int price) {
		Book book = bookJpaRepository.findById(id)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, id + "번 책이 없어요"));
		book.changeInfo(null, null, price);
		return BookResponse.from(book);
	}

	private void slowDatabase() {
		try {
			Thread.sleep(SLOW_DB_MILLIS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
