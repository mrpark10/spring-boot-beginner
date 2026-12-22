package com.example.demo.redis;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations.TypedTuple;
import org.springframework.stereotype.Service;

import com.example.demo.lesson8.BookJpaRepository;

import lombok.RequiredArgsConstructor;

/*
 * ===== Redis 10장: 인기 책 순위 — Sorted Set =====
 *
 *   ZINCRBY ranking:books 1 {책id}        → 볼 때마다 점수 +1 (자동으로 점수 순 정렬 유지)
 *   ZREVRANGE ranking:books 0 2 WITHSCORES → 점수 높은 순 3개
 *
 * DB 로 하면? 볼 때마다 UPDATE books SET views = views + 1 → 인기 책 한 줄에 쓰기가 몰려서 느려지고 잠금 경쟁.
 * Redis 는 메모리에서 바로 더해서 초당 수만 번도 거뜬해요.
 */
@Service
@Profile("redis")
@RequiredArgsConstructor
public class RankingService {

	static final String KEY = "ranking:books";

	private final StringRedisTemplate redis;
	private final BookJpaRepository bookJpaRepository;

	public record RankItem(int rank, long bookId, String title, long views) {
	}

	public long view(long bookId) {
		Double score = redis.opsForZSet().incrementScore(KEY, String.valueOf(bookId), 1);
		return score == null ? 0 : score.longValue();
	}

	public List<RankItem> top(int n) {
		Set<TypedTuple<String>> tuples = redis.opsForZSet().reverseRangeWithScores(KEY, 0, n - 1);
		List<RankItem> result = new ArrayList<>();
		if (tuples == null) {
			return result;
		}
		int rank = 1;
		for (TypedTuple<String> t : tuples) {
			long id = Long.parseLong(t.getValue());
			String title = bookJpaRepository.findById(id).map(b -> b.getTitle()).orElse("(없는 책)");
			result.add(new RankItem(rank++, id, title, t.getScore() == null ? 0 : t.getScore().longValue()));
		}
		return result;
	}

	public void clear() {
		redis.delete(KEY);
	}
}
