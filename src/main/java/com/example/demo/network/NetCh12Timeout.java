package com.example.demo.network;

import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

/**
 * ===== 네트워크 12장: 자주 만나는 네트워크 에러 3가지 =====
 *
 * ▶ ./gradlew -q runNet -Pdemo=NetCh12Timeout
 *
 *   ① Connection refused : 그 포트에 아무도 없음 (서버가 꺼짐, 포트 번호 틀림)       → 바로 실패
 *   ② connect timed out  : 상대에게 닿지도 않음 (방화벽·보안 그룹이 조용히 버림)      → 기다리다 실패
 *      (네트워크 환경에 따라 "No route to host" 로 바로 실패하기도 해요 — 길 자체가 없다는 뜻)
 *   ③ Read timed out     : 연결은 됐는데 답이 안 옴 (서버가 너무 느림, 멈춤)          → 기다리다 실패
 *
 * 타임아웃을 안 걸면? ②③ 에서 몇 분씩, 최악엔 영원히 기다려요 → 서버 스레드가 다 묶여서 전체 장애 😱
 */
public class NetCh12Timeout {

	public static void main(String[] args) throws Exception {
		// ① 아무도 없는 포트 — 빈 포트를 하나 얻고 바로 닫아서 "비어 있는 게 확실한" 포트를 만들어요
		int emptyPort;
		try (ServerSocket temp = new ServerSocket(0)) {
			emptyPort = temp.getLocalPort();
		}
		attempt("① 닫힌 포트에 연결", () -> {
			try (Socket s = new Socket()) {
				s.connect(new InetSocketAddress("127.0.0.1", emptyPort), 2000);
			}
		});

		// ② 닿지 않는 주소 (10.255.255.1 은 보통 아무도 답하지 않는 사설 주소)
		attempt("② 응답 없는 주소에 연결 (2초 제한)", () -> {
			try (Socket s = new Socket()) {
				s.connect(new InetSocketAddress("10.255.255.1", 80), 2000);
			}
		});

		// ③ 연결은 받아 주지만 아무 말도 안 하는 서버
		try (ServerSocket silent = new ServerSocket(0)) {
			attempt("③ 답 없는 서버에서 읽기 (1초 제한)", () -> {
				try (Socket s = new Socket()) {
					s.connect(new InetSocketAddress("127.0.0.1", silent.getLocalPort()), 2000);  // 연결은 OK
					s.setSoTimeout(1000);                                                       // 읽기 1초 제한
					s.getInputStream().read();
				}
			});
		}
		System.out.println("""

				💡 스프링에서 다른 서버(API)를 부를 때도 꼭 타임아웃을 걸어요.
				   예) RestClient / HttpClient 의 connectTimeout 2초, readTimeout 5초""");
	}

	interface Action {
		void run() throws Exception;
	}

	private static void attempt(String title, Action action) {
		long start = System.nanoTime();
		try {
			action.run();
			System.out.println(title + " → 성공?!");
		} catch (ConnectException e) {
			System.out.printf("%s → ❌ ConnectException: %s (%.0f ms)%n", title, e.getMessage(), ms(start));
		} catch (SocketTimeoutException e) {
			System.out.printf("%s → ⏰ SocketTimeoutException: %s (%.0f ms)%n", title, e.getMessage(), ms(start));
		} catch (Exception e) {
			System.out.printf("%s → ❌ %s: %s (%.0f ms)%n", title, e.getClass().getSimpleName(), e.getMessage(), ms(start));
		}
	}

	private static double ms(long start) {
		return (System.nanoTime() - start) / 1_000_000.0;
	}
}
