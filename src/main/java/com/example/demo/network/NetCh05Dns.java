package com.example.demo.network;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;

/**
 * ===== 네트워크 5장: DNS — 이름을 IP 로 바꾸기 =====
 *
 * ▶ ./gradlew -q runNet -Pdemo=NetCh05Dns   (인터넷 연결 필요)
 *
 * 사람은 "naver.com" 을 기억하고, 컴퓨터는 "223.130.200.107" 같은 숫자로 찾아가요.
 * 그 사이 전화번호부 역할이 DNS 예요.
 */
public class NetCh05Dns {

	public static void main(String[] args) {
		for (String host : new String[] {"localhost", "example.com", "github.com", "없는도메인-gujeuk-12345.com"}) {
			lookup(host);
		}

		// 같은 이름을 두 번 물으면? 두 번째는 저장해 둔 답(캐시)을 써서 훨씬 빨라요
		System.out.println("\n⏱ 캐시 효과 (wikipedia.org — 아직 안 물어본 이름)");
		for (int i = 1; i <= 2; i++) {
			long start = System.nanoTime();
			try {
				InetAddress.getByName("wikipedia.org");
			} catch (UnknownHostException e) {
				System.out.println("   인터넷이 안 되는 것 같아요");
				return;
			}
			System.out.printf("   %d번째: %.2f ms%n", i, (System.nanoTime() - start) / 1_000_000.0);
		}
		System.out.println("""

				💡 실제 DNS 조회 순서 (5장)
				   ① 내 컴퓨터 캐시 / hosts 파일 → ② 공유기·통신사 DNS 서버(리졸버)
				   → ③ 루트(.) → ④ .com 담당 → ⑤ example.com 담당 서버가 최종 답
				   답에는 TTL(유효 시간)이 붙어 있어서 그동안은 다시 안 물어봐요.""");
	}

	private static void lookup(String host) {
		long start = System.nanoTime();
		try {
			InetAddress[] all = InetAddress.getAllByName(host);
			System.out.printf("🔎 %-28s → %s  (%.0f ms)%n", host,
					Arrays.stream(all).map(InetAddress::getHostAddress).toList(), (System.nanoTime() - start) / 1_000_000.0);
		} catch (UnknownHostException e) {
			System.out.printf("🔎 %-28s → ❌ 그런 이름 없음 (UnknownHostException)%n", host);
		}
	}
}
