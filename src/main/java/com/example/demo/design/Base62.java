package com.example.demo.design;

/**
 * ===== 시스템 설계 4장: URL 단축기 — 숫자 id 를 짧은 글자로 =====
 * 0-9, a-z, A-Z 62글자로 숫자를 적어요 (10진법 → 62진법).
 *   125 → "21"  (2×62 + 1)
 *   7자리면 62^7 ≈ 3.5조 개
 */
public final class Base62 {

	static final String ALPHABET = "0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";

	private Base62() {
	}

	public static String encode(long value) {
		if (value < 0) {
			throw new IllegalArgumentException("음수는 안 돼요: " + value);
		}
		if (value == 0) {
			return "0";
		}
		StringBuilder sb = new StringBuilder();
		while (value > 0) {
			sb.append(ALPHABET.charAt((int) (value % 62)));
			value /= 62;
		}
		return sb.reverse().toString();
	}

	public static long decode(String text) {
		long value = 0;
		for (char c : text.toCharArray()) {
			int digit = ALPHABET.indexOf(c);
			if (digit < 0) {
				throw new IllegalArgumentException("Base62 글자가 아니에요: " + c);
			}
			value = Math.multiplyExact(value, 62) + digit;     // 넘치면 예외 (조용히 틀린 값 대신)
		}
		return value;
	}
}
