package com.example.demo.network;

import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.time.Instant;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * ===== 네트워크 7장: HTTPS(TLS) 인증서 직접 보기 =====
 *
 * ▶ ./gradlew -q runNet -Pdemo=NetCh07Tls            (기본: github.com)
 * ▶ ./gradlew -q runNet -Pdemo=NetCh07Tls --args=naver.com
 *
 * 브라우저 주소창의 🔒 를 눌렀을 때 보이는 정보를 코드로 꺼내 봐요. (인터넷 연결 필요)
 */
public class NetCh07Tls {

	public static void main(String[] args) {
		String host = args.length > 0 ? args[0] : "github.com";
		SSLSocketFactory factory = (SSLSocketFactory) SSLSocketFactory.getDefault();
		try (SSLSocket socket = (SSLSocket) factory.createSocket(host, 443)) {
			socket.setSoTimeout(5000);
			long start = System.nanoTime();
			socket.startHandshake();   // ← TLS 악수: 인증서 확인 + 암호 열쇠 정하기
			System.out.printf("🤝 %s:443 TLS 악수 완료 (%.0f ms)%n", host, (System.nanoTime() - start) / 1_000_000.0);
			System.out.println("   프로토콜: " + socket.getSession().getProtocol() + "  (TLSv1.3 이 최신)");
			System.out.println("   암호 방식: " + socket.getSession().getCipherSuite());

			Certificate[] chain = socket.getSession().getPeerCertificates();
			System.out.println("\n📜 인증서 사슬 (서버 인증서 → 중간 기관 → 최상위 기관)");
			for (int i = 0; i < chain.length; i++) {
				X509Certificate cert = (X509Certificate) chain[i];
				System.out.println("   [" + i + "] 주인:   " + cert.getSubjectX500Principal().getName());
				System.out.println("       발급자: " + cert.getIssuerX500Principal().getName());
				long days = Duration.between(Instant.now(), cert.getNotAfter().toInstant()).toDays();
				System.out.println("       만료까지: " + days + "일");
			}
			System.out.println("""

					💡 자바(브라우저)는 "최상위 기관" 목록을 미리 갖고 있어요.
					   사슬을 따라 올라가 그 목록에 있는 기관이 보증하면 → 🔒 믿을 수 있는 서버!
					   AWS 8장의 certbot(Let's Encrypt)이 바로 이 인증서를 무료로 받아 주는 도구예요.""");
		} catch (Exception e) {
			System.out.println("❌ 연결 실패: " + e.getClass().getSimpleName() + " - " + e.getMessage());
			System.out.println("   인터넷 연결을 확인하거나 다른 사이트로 해 보세요: --args=naver.com");
		}
	}
}
