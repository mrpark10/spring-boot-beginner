package com.example.demo.design;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * ===== 시스템 설계 과정: 알고리즘을 숫자로 직접 확인 =====
 *   ./gradlew -q runDesign -Pdemo=base62 | snowflake | hash | bucket | lru | estimate
 */
public class DesignDemo {

	public static void main(String[] args) throws Exception {
		String demo = args.length > 0 ? args[0] : "base62";
		switch (demo) {
			case "base62" -> base62();
			case "snowflake" -> snowflake();
			case "hash" -> hashing();
			case "bucket" -> bucket();
			case "lru" -> lru();
			case "estimate" -> estimate();
			default -> System.out.println("모르는 demo: " + demo);
		}
	}

	static void base62() {
		for (long n : new long[] {0, 61, 62, 125, 1_000_000, 3_521_614_606_207L}) {
			System.out.printf("%,20d → %-8s → %,d%n", n, Base62.encode(n), Base62.decode(Base62.encode(n)));
		}
		System.out.printf("7자리로 만들 수 있는 개수: 62^7 = %,d%n", (long) Math.pow(62, 7));
	}

	static void snowflake() {
		SnowflakeIdGenerator gen = new SnowflakeIdGenerator(7);
		for (int i = 0; i < 3; i++) {
			long id = gen.nextId();
			System.out.printf("%d  (%s)  base62=%s%n", id, SnowflakeIdGenerator.explain(id), Base62.encode(id));
		}
		long start = System.nanoTime();
		int n = 1_000_000;
		java.util.Set<Long> ids = new java.util.HashSet<>();
		for (int i = 0; i < n; i++) {
			ids.add(gen.nextId());
		}
		System.out.printf("%,d개 만들기: %d ms, 겹친 것: %d개%n", n, (System.nanoTime() - start) / 1_000_000, n - ids.size());
	}

	static void hashing() {
		int keys = 100_000;
		// ① 나머지 방식
		int movedMod = 0;
		for (int i = 0; i < keys; i++) {
			int h = Math.floorMod(("user:" + i).hashCode(), Integer.MAX_VALUE);
			if (h % 3 != h % 4) {
				movedMod++;
			}
		}
		System.out.printf("hash %% N  : 서버 3 → 4 대, 옮겨간 키 %,d / %,d (%.1f%%)%n", movedMod, keys, movedMod * 100.0 / keys);
		// ② 안정 해시
		ConsistentHashRing ring = new ConsistentHashRing(100);
		for (String s : new String[] {"A", "B", "C"}) {
			ring.addServer(s);
		}
		Map<String, String> before = new HashMap<>();
		for (int i = 0; i < keys; i++) {
			before.put("user:" + i, ring.serverFor("user:" + i));
		}
		ring.addServer("D");
		int moved = 0;
		Map<String, Integer> load = new TreeMap<>();
		for (int i = 0; i < keys; i++) {
			String now = ring.serverFor("user:" + i);
			load.merge(now, 1, Integer::sum);
			if (!now.equals(before.get("user:" + i))) {
				moved++;
			}
		}
		System.out.printf("안정 해시  : 서버 3 → 4 대, 옮겨간 키 %,d / %,d (%.1f%%)%n", moved, keys, moved * 100.0 / keys);
		System.out.println("4대일 때 서버별 키 수 (가상 노드 100개): " + load);
		ConsistentHashRing few = new ConsistentHashRing(1);
		for (String s : new String[] {"A", "B", "C", "D"}) {
			few.addServer(s);
		}
		Map<String, Integer> fewLoad = new TreeMap<>();
		for (int i = 0; i < keys; i++) {
			fewLoad.merge(few.serverFor("user:" + i), 1, Integer::sum);
		}
		System.out.println("4대일 때 서버별 키 수 (가상 노드 1개)  : " + fewLoad);
	}

	static void bucket() throws InterruptedException {
		TokenBucket bucket = new TokenBucket(5, 2);       // 최대 5개, 초당 2개 충전
		StringBuilder burst = new StringBuilder();
		for (int i = 0; i < 8; i++) {
			burst.append(bucket.tryConsume() ? "O" : "X");
		}
		System.out.println("한꺼번에 8번: " + burst + "   (쌓아 둔 5개까지 허용)");
		Thread.sleep(1000);
		StringBuilder later = new StringBuilder();
		for (int i = 0; i < 4; i++) {
			later.append(bucket.tryConsume() ? "O" : "X");
		}
		System.out.println("1초 뒤 4번  : " + later + "   (1초에 2개 충전)");
	}

	static void lru() {
		LruCache<String, String> cache = new LruCache<>(3);
		cache.put("A", "1");
		cache.put("B", "2");
		cache.put("C", "3");
		System.out.println("A, B, C 넣음         : " + cache.keySet());
		cache.get("A");
		System.out.println("A 를 읽음            : " + cache.keySet() + "  (A 가 맨 뒤로 = 최근)");
		cache.put("D", "4");
		System.out.println("D 넣음 (꽉 차서 하나 버림): " + cache.keySet() + "  (가장 오래 안 쓴 B 가 빠짐)");
	}

	static void estimate() {
		long dau = 10_000_000;                 // 하루 사용자 1천만
		double writesPerUser = 0.1;            // 10명 중 1명이 하루 1개 단축 URL 생성
		double readRatio = 100;                // 읽기 : 쓰기 = 100 : 1
		double writesPerDay = dau * writesPerUser;
		double writeQps = writesPerDay / 86_400;
		double readQps = writeQps * readRatio;
		long bytesPerRow = 500;                // 원래 URL + 짧은 코드 + 시각 등
		double storage5y = writesPerDay * 365 * 5 * bytesPerRow;
		System.out.printf("쓰기: 하루 %,.0f 건 → 평균 %,.0f QPS (최대는 평균의 2~3배 → 약 %,.0f)%n", writesPerDay, writeQps, writeQps * 3);
		System.out.printf("읽기: 평균 %,.0f QPS (최대 약 %,.0f)%n", readQps, readQps * 3);
		System.out.printf("5년 저장: %,.0f 건 × %d B = %.1f TB%n", writesPerDay * 365 * 5, bytesPerRow, storage5y / 1e12);
		System.out.printf("자주 읽는 20%% 를 캐시: 하루 읽는 URL 수 기준 %.1f GB%n", readQps * 86_400 * 0.2 * bytesPerRow / 1e9);
	}
}
