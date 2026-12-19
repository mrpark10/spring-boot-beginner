package com.example.demo.homework.network;

import java.net.ServerSocket;

/*
 * ===== 네트워크 과제 8번 (4장) — 대문자 메아리 서버 =====
 *
 * NetCh04TcpEcho 를 참고해서 handleOneClient 를 채우세요.
 *   - server.accept() 로 손님 한 명을 받고
 *   - 손님이 보낸 줄을 읽을 때마다 "대문자로 바꿔서" 한 줄로 돌려줘요   ("hello" → "HELLO")
 *   - 손님이 "QUIT" 을 보내면 "BYE" 를 보내고 연결을 닫아요
 *   - 글자는 UTF-8 로 읽고 써요
 *
 * 채점기가 ServerSocket(0) 을 만들어서 이 메서드를 다른 스레드로 부르고, 손님 역할을 해요.
 */
public class EchoHomework {

	public static void handleOneClient(ServerSocket server) throws Exception {
		throw new UnsupportedOperationException("TODO 8번");
	}
}
