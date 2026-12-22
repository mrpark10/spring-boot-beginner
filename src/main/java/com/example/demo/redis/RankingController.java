package com.example.demo.redis;

import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.redis.RankingService.RankItem;

import lombok.RequiredArgsConstructor;

/*
 * Redis 10장 API
 *   POST   /redis/ranking/books/{id}/view   → 조회수 +1
 *   GET    /redis/ranking?top=3             → 인기 순위
 *   DELETE /redis/ranking                   → 초기화
 */
@RestController
@RequestMapping("/redis/ranking")
@Profile("redis")
@RequiredArgsConstructor
public class RankingController {

	private final RankingService rankingService;

	@PostMapping("/books/{id}/view")
	public Map<String, Object> view(@PathVariable long id) {
		return Map.of("bookId", id, "views", rankingService.view(id));
	}

	@GetMapping
	public List<RankItem> top(@RequestParam(defaultValue = "3") int top) {
		return rankingService.top(top);
	}

	@DeleteMapping
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void clear() {
		rankingService.clear();
	}
}
