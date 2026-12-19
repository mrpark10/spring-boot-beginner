package com.example.demo.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ===== 네트워크 10장: 브라우저로 접속할 수 있는 나만의 웹 서버 =====
 *
 * ▶ ./gradlew -q runNet -Pdemo=NetCh10MiniServer     → 브라우저에서 http://localhost:8089
 *   (끄기: 터미널에서 Ctrl + C)
 *
 * 톰캣이 하는 일의 아주 작은 버전이에요.
 *   - 손님이 올 때마다 스레드 풀의 일꾼 한 명에게 맡겨요 (동시에 여러 명 처리)
 *   - 경로에 따라 다른 답을 줘요 (= 스프링의 @GetMapping)
 */
public class NetCh10MiniServer {

	public static void main(String[] args) throws Exception {
		int port = args.length > 0 ? Integer.parseInt(args[0]) : 8089;
		ExecutorService workers = Executors.newFixedThreadPool(10);   // 일꾼 10명 (톰캣 기본은 200명)
		try (ServerSocket server = new ServerSocket(port)) {
			System.out.println("🌐 http://localhost:" + port + " 에서 기다리는 중... (Ctrl+C 로 끄기)");
			while (true) {
				Socket socket = server.accept();
				workers.submit(() -> handle(socket));
			}
		}
	}

	private static void handle(Socket socket) {
		try (socket) {
			BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
			String requestLine = in.readLine();
			if (requestLine == null) {
				return;
			}
			String line;
			String userAgent = "?";
			while ((line = in.readLine()) != null && !line.isEmpty()) {
				if (line.toLowerCase().startsWith("user-agent:")) {
					userAgent = line.substring(11).strip();
				}
			}
			System.out.println("[" + Thread.currentThread().getName() + "] " + requestLine);

			String path = requestLine.split(" ")[1];
			int status = 200;
			String type = "text/html; charset=UTF-8";
			String body;
			switch (path) {
				case "/" -> body = "<h1>안녕! 나만의 웹 서버예요 👋</h1><ul>"
						+ "<li><a href='/time'>/time</a> 지금 시각 (JSON)</li>"
						+ "<li><a href='/whoami'>/whoami</a> 내 브라우저 정보</li>"
						+ "<li><a href='/nothing'>/nothing</a> 없는 페이지 (404)</li></ul>";
				case "/time" -> {
					type = "application/json; charset=UTF-8";
					body = "{\"now\": \"" + LocalTime.now().withNano(0) + "\"}";
				}
				case "/whoami" -> body = "<p>당신의 주소: " + socket.getRemoteSocketAddress() + "</p><p>브라우저: " + userAgent + "</p>";
				default -> {
					status = 404;
					body = "<h1>404 — 그런 페이지 없어요</h1>";
				}
			}
			byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
			String head = "HTTP/1.1 " + status + (status == 200 ? " OK" : " Not Found") + "\r\n"
					+ "Content-Type: " + type + "\r\n"
					+ "Content-Length: " + bytes.length + "\r\n"
					+ "Connection: close\r\n\r\n";
			OutputStream out = socket.getOutputStream();
			out.write(head.getBytes(StandardCharsets.UTF_8));
			out.write(bytes);
		} catch (Exception e) {
			System.out.println("에러: " + e.getMessage());
		}
	}
}
