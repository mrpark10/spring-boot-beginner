package com.example.demo.design;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ===== 시스템 설계 3장: LRU 캐시 — 가장 오래 안 쓴 것부터 버리기 =====
 * LinkedHashMap(accessOrder = true) 은 get/put 할 때마다 그 항목을 맨 뒤로 옮겨요.
 * 꽉 차면 맨 앞(가장 오래 안 쓴 것)을 지워요. Redis 의 maxmemory-policy allkeys-lru 와 같은 생각.
 * (여러 스레드가 같이 쓰려면 Collections.synchronizedMap 이나 Caffeine 같은 라이브러리를)
 */
public class LruCache<K, V> extends LinkedHashMap<K, V> {

	private final int maxSize;

	public LruCache(int maxSize) {
		super(16, 0.75f, true);
		this.maxSize = maxSize;
	}

	@Override
	protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
		return size() > maxSize;
	}
}
