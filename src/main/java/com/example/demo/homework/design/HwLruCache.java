package com.example.demo.homework.design;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/*
 * 시스템 설계와 면접 과제 2번 (3장 · 11장 면접 단골) — LinkedHashMap 없이 LRU 캐시 만들기
 *
 *  - get(key): 있으면 값 (그리고 "최근에 쓴 것" 으로), 없으면 null
 *  - put(key, value): 넣거나 바꾸기 (최근으로). 크기가 capacity 를 넘으면 가장 오래 안 쓴 것을 버리기
 *  - keys(): 오래된 것 → 최근 것 순서의 키 목록
 *  - get·put 모두 O(1) — HashMap(키 → 노드) + 양쪽으로 이어진 목록(Node)으로
 *  (LinkedHashMap, java.util.LinkedList 는 쓰지 마세요 — 채점기가 확인하진 않지만 면접에선 직접 만들라고 해요)
 */
public class HwLruCache<K, V> {

	private static final class Node<K, V> {
		K key;
		V value;
		Node<K, V> prev;
		Node<K, V> next;

		Node(K key, V value) {
			this.key = key;
			this.value = value;
		}
	}

	private final int capacity;
	private final Map<K, Node<K, V>> map = new HashMap<>();
	// 힌트: 가짜 머리(head)·꼬리(tail) 노드를 두면 빈 목록 처리가 쉬워요.  head ⇄ (오래된) ... (최근) ⇄ tail

	public HwLruCache(int capacity) {
		this.capacity = capacity;
	}

	public V get(K key) {
		throw new UnsupportedOperationException("TODO 2번");
	}

	public void put(K key, V value) {
		throw new UnsupportedOperationException("TODO 2번");
	}

	public List<K> keys() {
		throw new UnsupportedOperationException("TODO 2번");
	}
}
