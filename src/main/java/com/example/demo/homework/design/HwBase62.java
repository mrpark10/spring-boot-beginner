package com.example.demo.homework.design;

/*
 * ===== 시스템 설계와 면접 과제 =====  (시스템설계와면접/ 각 장 연습문제)
 *
 * ▶ 채점: ./gradlew homework -Phw=design
 *
 * 1번 (4장) Base62 — 글자 순서는 "0-9, a-z, A-Z" (ALPHABET 그대로 쓰세요)
 *   encode(125) → "21",  encode(0) → "0",  decode("21") → 125
 *   음수 encode, ALPHABET 에 없는 글자 decode 는 IllegalArgumentException
 *   (com.example.demo.design.Base62 를 보지 말고 먼저 직접 해 보세요!)
 */
public final class HwBase62 {

	static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

	private HwBase62() {
	}

	public static String encode(long value) {
		throw new UnsupportedOperationException("TODO 1번");
	}

	public static long decode(String text) {
		throw new UnsupportedOperationException("TODO 1번");
	}
}
