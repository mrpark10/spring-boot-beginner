package com.example.demo.network;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * ===== 네트워크 6장: HTTP 는 그냥 "약속된 모양의 글자" =====
 *
 * ▶ ./gradlew -q runNet -Pdemo=NetCh06RawHttp
 *
 * 1부: 소켓으로 아주 작은 HTTP 서버를 열고, 소켓으로 HTTP 글자를 직접 써서 보내 봐요.
 * 2부: 자바 HttpClient 로 같은 요청을 편하게 보내 봐요.
 */
public class NetCh06RawHttp {

	public static void main(String[] args) throws Exception {
		try (ServerSocket server = new ServerSocket(0)) {
			int port = server.getLocalPort();
			Thread serverThread = new Thread(() -> {
				for (int i = 0; i < 2; i++) {
					handle(server);
				}
			});
			serverThread.start();

			// ===== 1부: 맨손으로 HTTP 요청 쓰기 =====
			String request = "GET /books?page=2 HTTP/1.1\r\n"   // ① 요청 줄: 메서드 경로 버전
					+ "Host: localhost:" + port + "\r\n"          // ② 헤더들 (이름: 값)
					+ "User-Agent: my-hand\r\n"
					+ "Connection: close\r\n"
					+ "\r\n";                                     // ③ 빈 줄 = "헤더 끝!"  (GET 은 본문 없음)
			System.out.println("========== 내가 보낸 글자 그대로 ==========");
			System.out.print(request.replace("\r\n", "↵\n"));
			try (Socket socket = new Socket("127.0.0.1", port)) {
				socket.getOutputStream().write(request.getBytes(StandardCharsets.UTF_8));
				String response = new String(socket.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
				System.out.println("========== 서버가 보낸 글자 그대로 ==========");
				System.out.println(response.replace("\r\n", "↵\n"));
			}

			// ===== 2부: HttpClient (실무에서는 이렇게) =====
			HttpClient client = HttpClient.newHttpClient();
			HttpResponse<String> res = client.send(
					HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/hello")).GET().build(),
					HttpResponse.BodyHandlers.ofString());
			System.out.println("========== HttpClient ==========");
			System.out.println("상태코드: " + res.statusCode());
			System.out.println("Content-Type: " + res.headers().firstValue("content-type").orElse("?"));
			System.out.println("본문: " + res.body());
			serverThread.join();
		}
		System.out.println("""

				💡 스프링이 해 주던 일
				   요청 줄 "GET /books?page=2" 를 읽고 → @GetMapping("/books") 메서드를 찾고
				   → ?page=2 를 @RequestParam int page 로 바꾸고 → 돌려준 객체를 JSON 글자로 써서
				   → "HTTP/1.1 200 OK ... Content-Type: application/json ..." 응답을 보내요.""");
	}

	/** 아주 작은 HTTP 서버: 요청 줄과 헤더를 읽고, 경로를 그대로 알려 주는 응답을 보내요. */
	private static void handle(ServerSocket server) {
		try (Socket socket = server.accept()) {
			InputStream in = socket.getInputStream();
			BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
			String requestLine = reader.readLine();          // "GET /books?page=2 HTTP/1.1"
			String line;
			while ((line = reader.readLine()) != null && !line.isEmpty()) {
				// 헤더는 빈 줄이 나올 때까지 읽어요
			}
			String path = requestLine.split(" ")[1];
			String body = "{\"youAsked\": \"" + path + "\"}";
			byte[] bodyBytes = body.getBytes(StandardCharsets.UTF_8);
			String head = "HTTP/1.1 200 OK\r\n"
					+ "Content-Type: application/json; charset=UTF-8\r\n"
					+ "Content-Length: " + bodyBytes.length + "\r\n"   // 본문 "바이트" 수 (한글은 3바이트!)
					+ "Connection: close\r\n"
					+ "\r\n";
			OutputStream out = socket.getOutputStream();
			out.write(head.getBytes(StandardCharsets.UTF_8));
			out.write(bodyBytes);
			out.flush();
		} catch (Exception e) {
			System.out.println("서버 에러: " + e.getMessage());
		}
	}
}
