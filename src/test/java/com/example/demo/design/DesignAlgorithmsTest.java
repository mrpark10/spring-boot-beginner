package com.example.demo.design;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** 시스템 설계 과정 — 알고리즘 단위 테스트 (시계를 바꿔 끼워서 시간에 흔들리지 않게) */
class DesignAlgorithmsTest {

	@ParameterizedTest
	@ValueSource(longs = {0, 1, 61, 62, 3843, 3844, 1_000_000, Long.MAX_VALUE})
	void Base62_는_되돌릴_수_있다(long n) {
		assertThat(Base62.decode(Base62.encode(n))).isEqualTo(n);
	}

	@Test
	void Base62_예() {
		assertThat(Base62.encode(125)).isEqualTo("21");
		assertThat(Base62.encode(61)).isEqualTo("Z");
		assertThatThrownBy(() -> Base62.decode("a-b")).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void Snowflake_같은_ms_에서는_순번이_오르고_겹치지_않는다() {
		AtomicLong now = new AtomicLong(SnowflakeIdGenerator.EPOCH + 1000);
		SnowflakeIdGenerator gen = new SnowflakeIdGenerator(3, now::get);
		long a = gen.nextId();
		long b = gen.nextId();
		assertThat(b).isEqualTo(a + 1);
		assertThat(SnowflakeIdGenerator.explain(a)).contains("machine=3 seq=0");
		now.incrementAndGet();
		assertThat(gen.nextId()).isGreaterThan(b);

		Set<Long> ids = new HashSet<>();
		SnowflakeIdGenerator real = new SnowflakeIdGenerator(1);
		for (int i = 0; i < 100_000; i++) {
			ids.add(real.nextId());
		}
		assertThat(ids).hasSize(100_000);
	}

	@Test
	void Snowflake_시계가_거꾸로_가면_멈춘다() {
		AtomicLong now = new AtomicLong(SnowflakeIdGenerator.EPOCH + 5000);
		SnowflakeIdGenerator gen = new SnowflakeIdGenerator(1, now::get);
		gen.nextId();
		now.addAndGet(-10);
		assertThatThrownBy(gen::nextId).isInstanceOf(IllegalStateException.class);
	}

	@Test
	void 안정_해시는_서버가_늘어도_일부만_옮겨간다() {
		ConsistentHashRing ring = new ConsistentHashRing(100);
		ring.addServer("A");
		ring.addServer("B");
		ring.addServer("C");
		String[] before = new String[10_000];
		for (int i = 0; i < before.length; i++) {
			before[i] = ring.serverFor("k" + i);
		}
		ring.addServer("D");
		int moved = 0;
		for (int i = 0; i < before.length; i++) {
			String now = ring.serverFor("k" + i);
			if (!now.equals(before[i])) {
				moved++;
				assertThat(now).as("옮겨간 키는 새 서버 D 로만").isEqualTo("D");
			}
		}
		assertThat(moved).as("약 1/4").isBetween(1500, 3500);
	}

	@Test
	void 토큰_버킷_버스트와_충전() {
		AtomicLong nanos = new AtomicLong();
		TokenBucket bucket = new TokenBucket(3, 1, nanos::get);
		assertThat(bucket.tryConsume()).isTrue();
		assertThat(bucket.tryConsume()).isTrue();
		assertThat(bucket.tryConsume()).isTrue();
		assertThat(bucket.tryConsume()).as("다 씀").isFalse();
		nanos.addAndGet(1_000_000_000L);           // 1초
		assertThat(bucket.tryConsume()).isTrue();
		assertThat(bucket.tryConsume()).isFalse();
		nanos.addAndGet(10_000_000_000L);          // 10초 — 그래도 최대 3개까지만
		assertThat(bucket.available()).isEqualTo(3.0);
	}

	@Test
	void LRU_는_가장_오래_안_쓴_것을_버린다() {
		LruCache<String, Integer> cache = new LruCache<>(2);
		cache.put("A", 1);
		cache.put("B", 2);
		cache.get("A");
		cache.put("C", 3);
		assertThat(cache.keySet()).containsExactly("A", "C");
	}
}
