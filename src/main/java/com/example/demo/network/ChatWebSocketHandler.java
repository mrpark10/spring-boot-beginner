package com.example.demo.network;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/*
 * ===== 네트워크 10장: 웹소켓 채팅방 =====
 *
 * HTTP 는 "손님이 물어봐야 서버가 답하는" 방식이에요. 서버가 먼저 말을 걸 수 없어요.
 * 웹소켓은 처음 한 번 HTTP 로 "업그레이드 해 주세요" 하고 나면, 연결을 끊지 않고
 * 양쪽이 아무 때나 메시지를 보낼 수 있어요. (채팅, 실시간 알림, 주식 시세...)
 *
 *   브라우저 → GET /network/chat  Upgrade: websocket   (HTTP 로 시작)
 *   서버     → 101 Switching Protocols                   (지금부터 웹소켓!)
 *   이후      ⇄ 메시지 ⇄ 메시지 ⇄ ...
 *
 * 브라우저로 해 보기: 서버 실행 → http://localhost:8080/chat.html 을 창 두 개로 열기
 */
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

	// 지금 연결된 사람들 (여러 스레드가 동시에 만지니까 안전한 Set)
	private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

	@Override
	public void afterConnectionEstablished(WebSocketSession session) throws IOException {
		sessions.add(session);
		broadcast("📢 누군가 들어왔어요 (현재 " + sessions.size() + "명)");
	}

	@Override
	protected void handleTextMessage(WebSocketSession session, TextMessage message) throws IOException {
		broadcast("💬 " + session.getId().substring(0, 4) + ": " + message.getPayload());
	}

	@Override
	public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws IOException {
		sessions.remove(session);
		broadcast("👋 누군가 나갔어요 (현재 " + sessions.size() + "명)");
	}

	private void broadcast(String text) throws IOException {
		for (WebSocketSession s : sessions) {
			if (s.isOpen()) {
				synchronized (s) {  // 한 세션에 동시에 두 메시지를 쓰면 에러가 나서 줄 세워요
					s.sendMessage(new TextMessage(text));
				}
			}
		}
	}
}
