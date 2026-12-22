package com.example.demo.homework.design;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.TreeMap;

/*
 * 시스템 설계와 면접 과제 5번 (3장) — 가상 노드가 있는 안정 해시
 *
 *  - addServer(s): 서버 s 를 원 위에 virtualNodes 개의 점으로 올리기 (점 이름 예: s + "#" + i, hash() 로 위치)
 *  - removeServer(s): 그 점들을 모두 빼기
 *  - serverFor(key): hash(key) 위치에서 시계 방향(값이 크거나 같은 쪽)으로 처음 만나는 서버.
 *                    끝까지 없으면 원의 처음으로. 서버가 없으면 IllegalStateException
 *  (힌트: TreeMap 의 ceilingEntry / firstEntry)
 *  채점: 서버 3 → 4 대에서 옮겨가는 키가 35% 미만, 4대가 각각 15~35% 를 맡는지
 */
public class HwHashRing {

	private final int virtualNodes;
	private final TreeMap<Long, String> ring = new TreeMap<>();

	public HwHashRing(int virtualNodes) {
		this.virtualNodes = virtualNodes;
	}

	public void addServer(String server) {
		throw new UnsupportedOperationException("TODO 5번");
	}

	public void removeServer(String server) {
		throw new UnsupportedOperationException("TODO 5번");
	}

	public String serverFor(String key) {
		throw new UnsupportedOperationException("TODO 5번");
	}

	/** 그대로 쓰세요 — 글자를 원 위의 위치(long)로 */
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
