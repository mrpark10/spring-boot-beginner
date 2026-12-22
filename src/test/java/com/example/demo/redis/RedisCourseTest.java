package com.example.demo.redis;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.jayway.jsonpath.JsonPath;

/**
 * ===== Redis 11장: 진짜 Redis 로 테스트 (Testcontainers) =====
 *
 * 테스트가 시작될 때 도커로 redis:7-alpine 을 띄우고, 끝나면 지워요.
 * @ServiceConnection 이 그 Redis 의 주소·포트를 스프링 설정(spring.data.redis.*)에 자동으로 넣어 줘요.
 * 도커가 꺼져 있으면 이 테스트는 실패하지 않고 "건너뛰어요" (disabledWithoutDocker).
 */
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("redis")
class RedisCourseTest {

	@Container
	@ServiceConnection(name = "redis")
	static GenericContainer<?> redisContainer = new GenericContainer<>("redis:7-alpine").withExposedPorts(6379);

	@Autowired
	MockMvc mockMvc;
	@Autowired
	StringRedisTemplate redis;
	@Autowired
	StockService stockService;

	@BeforeEach
	void clean() {
		redis.getConnectionFactory().getConnection().serverCommands().flushAll();
	}

	@Test
	void 값_저장과_TTL() throws Exception {
		mockMvc.perform(put("/redis/kv/greeting").param("value", "hello").param("ttlSeconds", "30"))
				.andExpect(status().isOk());
		mockMvc.perform(get("/redis/kv/greeting"))
				.andExpect(jsonPath("$.value").value("hello"))
				.andExpect(jsonPath("$.ttlSeconds").value(30));
		mockMvc.perform(get("/redis/kv/nothing")).andExpect(status().isNotFound());
	}

	@Test
	void 캐시_hit_과_변경시_삭제() throws Exception {
		long first = timed(() -> mockMvc.perform(get("/redis/books/2")).andExpect(status().isOk()));
		long second = timed(() -> mockMvc.perform(get("/redis/books/2")).andExpect(status().isOk()));
		assertThat(first).as("처음은 느린 DB (300ms 흉내)").isGreaterThanOrEqualTo(CachedBookService.SLOW_DB_MILLIS);
		assertThat(second).as("두 번째는 캐시").isLessThan(CachedBookService.SLOW_DB_MILLIS);
		assertThat(redis.hasKey("library::book::2")).isTrue();

		mockMvc.perform(patch("/redis/books/2/price").contentType(MediaType.APPLICATION_JSON).content("{\"price\": 11000}"))
				.andExpect(jsonPath("$.price").value(11000));
		assertThat(redis.hasKey("library::book::2")).as("값이 바뀌면 캐시 삭제").isFalse();
		mockMvc.perform(get("/redis/books/2")).andExpect(jsonPath("$.price").value(11000));
		mockMvc.perform(patch("/redis/books/2/price").contentType(MediaType.APPLICATION_JSON).content("{\"price\": 28000}"));
	}

	@Test
	void 요청_횟수_제한() throws Exception {
		for (int i = 0; i < RateLimitController.LIMIT; i++) {
			mockMvc.perform(get("/redis/limited")).andExpect(status().isOk());
		}
		mockMvc.perform(get("/redis/limited"))
				.andExpect(status().isTooManyRequests())
				.andExpect(header().string("Retry-After", "10"));
	}

	@Test
	void 로그인_실패_5번이면_잠김() throws Exception {
		for (int i = 0; i < 4; i++) {
			mockMvc.perform(post("/redis/login-attempts/a@b.com/fail")).andExpect(jsonPath("$.locked").value(false));
		}
		mockMvc.perform(post("/redis/login-attempts/a@b.com/fail"))
				.andExpect(jsonPath("$.locked").value(true))
				.andExpect(jsonPath("$.retryAfterSeconds").value(600));
		mockMvc.perform(delete("/redis/login-attempts/a@b.com")).andExpect(status().isNoContent());
		mockMvc.perform(get("/redis/login-attempts/a@b.com")).andExpect(jsonPath("$.fails").value(0));
	}

	@Test
	void 리프레시_토큰_회전과_재사용_감지() throws Exception {
		String json = mockMvc.perform(post("/redis/refresh-tokens/users/a@b.com"))
				.andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
		String token = JsonPath.read(json, "$.refreshToken");
		assertThat(redis.hasKey("refresh:" + token)).as("원문이 아니라 해시로 저장").isFalse();

		mockMvc.perform(post("/redis/refresh-tokens/rotate").contentType(MediaType.APPLICATION_JSON)
						.content("{\"refreshToken\": \"" + token + "\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(get("/redis/refresh-tokens/users/a@b.com")).andExpect(jsonPath("$.activeTokens").value(1));
		mockMvc.perform(post("/redis/refresh-tokens/rotate").contentType(MediaType.APPLICATION_JSON)
						.content("{\"refreshToken\": \"" + token + "\"}"))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/redis/refresh-tokens/users/a@b.com")).andExpect(jsonPath("$.activeTokens").value(0));
	}

	@Test
	void 동시에_100명_락과_원자적_감소는_정확하다() throws Exception {
		for (String mode : new String[] {"locked", "atomic"}) {
			mockMvc.perform(post("/redis/stock/9/race").param("mode", mode))
					.andExpect(jsonPath("$.left").value(0))
					.andExpect(jsonPath("$.success").value(100));
		}
		stockService.reset(9, 1);
		assertThat(stockService.decreaseAtomic(9)).isTrue();
		assertThat(stockService.decreaseAtomic(9)).as("0 이면 더 못 줄임").isFalse();
		assertThat(stockService.get(9)).isZero();
	}

	@Test
	void 인기_순위() throws Exception {
		for (long id : new long[] {3, 3, 3, 1, 1, 2}) {
			mockMvc.perform(post("/redis/ranking/books/" + id + "/view"));
		}
		mockMvc.perform(get("/redis/ranking").param("top", "2"))
				.andExpect(jsonPath("$[*].bookId", contains(3, 1)))
				.andExpect(jsonPath("$[0].views").value(3))
				.andExpect(jsonPath("$[0].title").value("데이터베이스 첫걸음"));
	}

	interface Action {
		void run() throws Exception;
	}

	private static long timed(Action action) throws Exception {
		long start = System.nanoTime();
		action.run();
		return (System.nanoTime() - start) / 1_000_000;
	}
}
