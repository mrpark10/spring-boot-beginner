package com.example.demo.network;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * ===== 네트워크 4장: TCP 로 직접 대화하기 (에코 서버) =====
 *
 * ▶ ./gradlew -q runNet -Pdemo=NetCh04TcpEcho
 *
 * 스프링이 해 주던 일을 맨손으로 해 봐요.
 *   서버: ServerSocket 으로 "문을 열고(listen)" 손님을 기다려요 (accept)
 *   손님: Socket 으로 "문을 두드려요(connect)" → 이때 3-way handshake 가 일어나요
 *   연결되면 둘 다 InputStream(듣기) / OutputStream(말하기) 으로 바이트를 주고받아요
 */
public class NetCh04TcpEcho {

	public static void main(String[] args) throws Exception {
		// 포트 0 = "아무 빈 방이나 주세요" → 운영체제가 남는 포트를 골라 줘요 (겹칠 걱정 없음)
		try (ServerSocket server = new ServerSocket(0)) {
			int port = server.getLocalPort();
			System.out.println("🏠 서버: " + port + "번 포트에서 손님 기다리는 중 (LISTEN)");

			Thread serverThread = new Thread(() -> serve(server));
			serverThread.start();

			try (Socket client = new Socket("127.0.0.1", port)) {   // ← 여기서 SYN → SYN+ACK → ACK
				System.out.println("🙋 손님: 연결됨! 내 쪽 포트 = " + client.getLocalPort()
						+ " (운영체제가 임시로 준 포트), 서버 포트 = " + client.getPort());
				PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8);
				BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
				for (String message : new String[] {"안녕하세요", "TCP 는 순서를 지켜요", "bye"}) {
					out.println(message);
					System.out.println("🙋 손님 → " + message);
					System.out.println("🙋 손님 ← " + in.readLine());
				}
			}   // close() → FIN 을 보내 연결 끊기 (4-way handshake)
			serverThread.join();
		}
		System.out.println("""

				💡 방금 일어난 일
				   1. 서버가 포트를 열고 기다림 (ServerSocket = 가게 문 열기)
				   2. 손님이 연결 (new Socket = 3-way handshake)
				   3. 줄 단위로 주고받음 — 보낸 순서대로, 빠짐없이 도착 (TCP 의 약속)
				   4. 손님이 close → 연결 끝
				   스프링의 내장 톰캣도 결국 이 ServerSocket 위에서 HTTP 글자를 읽고 써요! (6장)""");
	}

	private static void serve(ServerSocket server) {
		try (Socket socket = server.accept();   // 손님이 올 때까지 여기서 멈춰 있어요
				BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
				PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {
			System.out.println("🏠 서버: 손님 입장 — " + socket.getRemoteSocketAddress());
			String line;
			while ((line = in.readLine()) != null) {
				out.println("메아리: " + line);
				if (line.equals("bye")) {
					break;
				}
			}
		} catch (Exception e) {
			System.out.println("서버 에러: " + e.getMessage());
		}
	}
}
