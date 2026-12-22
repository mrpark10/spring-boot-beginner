package com.example.demo.redis;

import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.lesson8.BookResponse;

import lombok.RequiredArgsConstructor;

/*
 * ===== Redis 5장: 캐시 붙은 책 API =====
 *
 *   GET   /redis/books/1                 → 처음 0.3초, 두 번째부터 몇 ms
 *   GET   /redis/books/cheap?max=25000   → 목록 캐시 (TTL 1분)
 *   PATCH /redis/books/1/price  {"price": 15000}  → 값 바꾸고 캐시 지우기
 */
@RestController
@RequestMapping("/redis/books")
@Profile("redis")
@RequiredArgsConstructor
public class CachedBookController {

	private final CachedBookService cachedBookService;

	public record PriceRequest(int price) {
	}

	@GetMapping("/{id}")
	public BookResponse get(@PathVariable Long id) {
		return cachedBookService.getBook(id);
	}

	@GetMapping("/cheap")
	public List<BookResponse> cheap(@RequestParam int max) {
		return cachedBookService.cheapBooks(max);
	}

	@PatchMapping("/{id}/price")
	public BookResponse changePrice(@PathVariable Long id, @RequestBody PriceRequest request) {
		return cachedBookService.changePrice(id, request.price());
	}
}
