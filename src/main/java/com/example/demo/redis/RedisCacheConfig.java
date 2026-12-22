package com.example.demo.redis;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.cache.RedisCacheWriter;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;

import com.example.demo.lesson8.BookResponse;

import tools.jackson.databind.type.TypeFactory;

/*
 * ===== Redis 5장: 스프링 캐시를 Redis 에 저장하기 =====
 *
 * @EnableCaching 을 켜면 @Cacheable 이 붙은 메서드의 결과를 캐시에 넣고, 다음엔 꺼내 써요.
 * 캐시마다 "얼마 동안 믿을지(TTL)" 와 "어떤 모양으로 저장할지(JSON)" 를 정해요.
 *
 *   캐시 이름     키 예                 TTL     저장 모양
 *   book         library::book::1      10분    BookResponse JSON
 *   cheapBooks   library::cheapBooks::25000   1분   List<BookResponse> JSON
 *
 * ⚠️ 이 설정은 redis 프로필에서만 켜져요. (Redis 없이도 다른 강의 예제가 돌아가게)
 *    실행: docker run -d --name redis -p 6379:6379 redis:7-alpine
 *          ./gradlew bootRun --args='--spring.profiles.active=redis --server.port=8089'
 */
@Configuration
@Profile("redis")
@EnableCaching
public class RedisCacheConfig {

	@Bean
	public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
		RedisCacheConfiguration base = RedisCacheConfiguration.defaultCacheConfig()
				.prefixCacheNameWith("library::")      // 키 앞에 붙는 글자 (다른 앱과 섞이지 않게)
				.disableCachingNullValues();           // null 은 캐시하지 않기

		// 타입을 정확히 알려 주는 JSON 변환기 (어떤 클래스든 되살리는 "기본 타입 정보" 방식보다 안전해요)
		var bookJson = new JacksonJsonRedisSerializer<>(BookResponse.class);
		var bookListJson = new JacksonJsonRedisSerializer<List<BookResponse>>(
				TypeFactory.createDefaultInstance().constructCollectionType(List.class, BookResponse.class));

		// ⚠️ 스프링 데이터 Redis 4 는 캐시 쓰기·지우기를 기본으로 "비동기" 로 해요 (빠르게 하려고).
		//    그러면 @CacheEvict 직후 바로 읽을 때 옛 값이 잠깐 보일 수 있어요 (이 과정을 만들다 실제로 겪었어요!)
		//    immediateWrites() = 쓰기·지우기가 Redis 에 반영된 뒤에 다음 줄로 → "바꾸면 바로 보이게"
		RedisCacheWriter cacheWriter = RedisCacheWriter.create(connectionFactory, writer -> writer.immediateWrites());

		return RedisCacheManager.builder(cacheWriter)
				.cacheDefaults(base.entryTtl(Duration.ofMinutes(5)))
				.withInitialCacheConfigurations(Map.of(
						"book", base.entryTtl(Duration.ofMinutes(10))
								.serializeValuesWith(SerializationPair.fromSerializer(bookJson)),
						"cheapBooks", base.entryTtl(Duration.ofMinutes(1))
								.serializeValuesWith(SerializationPair.fromSerializer(bookListJson))))
				.build();
	}
}
