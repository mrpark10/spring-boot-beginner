package com.example.demo.design;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * ===== 시스템 설계 3장: 안정 해시 (Consistent Hashing) =====
 *
 * hash(key) % 서버 수  → 서버가 3 → 4 대가 되면 키 대부분이 다른 서버로 😱 (캐시가 한꺼번에 다 비어요)
 * 안정 해시: 서버와 키를 같은 "원(ring)" 위에 올리고, 키는 시계 방향으로 처음 만나는 서버로
 *           → 서버 하나가 늘거나 줄어도 약 1/N 의 키만 옮겨가요
 * 가상 노드: 서버 하나를 원 위에 여러 점으로 → 골고루 나뉘게
 */
public class ConsistentHashRing {

	private final int virtualNodes;
	private final TreeMap<Long, String> ring = new TreeMap<>();

	public ConsistentHashRing(int virtualNodes) {
		this.virtualNodes = virtualNodes;
	}

	public void addServer(String server) {
		for (int i = 0; i < virtualNodes; i++) {
			ring.put(hash(server + "#" + i), server);
		}
	}

	public void removeServer(String server) {
		for (int i = 0; i < virtualNodes; i++) {
			ring.remove(hash(server + "#" + i));
		}
	}

	public String serverFor(String key) {
		if (ring.isEmpty()) {
			throw new IllegalStateException("서버가 없어요");
		}
		SortedMap<Long, String> tail = ring.tailMap(hash(key));          // 내 위치부터 시계 방향
		Map.Entry<Long, String> first = tail.isEmpty() ? ring.firstEntry() : Map.entry(tail.firstKey(), tail.get(tail.firstKey()));
		return first.getValue();                                          // 끝까지 없으면 원의 처음으로 (한 바퀴)
	}

	static long hash(String text) {
		try {
			byte[] d = MessageDigest.getInstance("MD5").digest(text.getBytes(StandardCharsets.UTF_8));
			long h = 0;
			for (int i = 0; i < 8; i++) {
				h = (h << 8) | (d[i] & 0xFF);
			}
			return h;
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
