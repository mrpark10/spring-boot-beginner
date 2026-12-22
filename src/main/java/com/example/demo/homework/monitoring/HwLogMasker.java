package com.example.demo.homework.monitoring;

/*
 * 모니터링과 로그 과제 5번 (2장) — 로그에 개인정보를 그대로 남기지 않기
 *
 *  maskPhone("010-1234-5678") → "010-****-5678"      (가운데 자리를 같은 길이의 * 로)
 *  maskPhone("01012345678")   → "010****5678"         (하이픈 없어도: 앞 3, 뒤 4 만 남기기)
 *  maskEmail("chulsoo@example.com") → "ch*****@example.com"   (@ 앞은 2글자만 남기고 나머지 * )
 *  maskEmail("a@b.com")       → "a@b.com"             (2글자 이하면 그대로)
 *  null 이 들어오면 null
 */
public final class HwLogMasker {

	private HwLogMasker() {
	}

	public static String maskPhone(String phone) {
		throw new UnsupportedOperationException("TODO 5번");
	}

	public static String maskEmail(String email) {
		throw new UnsupportedOperationException("TODO 5번");
	}
}
