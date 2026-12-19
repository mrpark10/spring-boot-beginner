package com.example.demo.network;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.net.URI;

/**
 * 네트워크 10장: 진짜 서버를 빈 포트로 켜고, 손님 두 명이 웹소켓으로 대화해요.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChatWebSocketTest {

	@LocalServerPort
	int port;

	private WebSocketSession connect(BlockingQueue<String> inbox) throws Exception {
		WebSocketHttpHeaders headers = new WebSocketHttpHeaders();
		headers.setOrigin("http://localhost:8080");
		return new StandardWebSocketClient().execute(new TextWebSocketHandler() {
			@Override
			protected void handleTextMessage(WebSocketSession session, TextMessage message) {
				inbox.add(message.getPayload());
			}
		}, headers, URI.create("ws://localhost:" + port + "/network/chat")).get(5, TimeUnit.SECONDS);
	}

	@Test
	void 한_사람이_보낸_메시지를_모두가_받는다() throws Exception {
		BlockingQueue<String> aliceInbox = new LinkedBlockingQueue<>();
		BlockingQueue<String> bobInbox = new LinkedBlockingQueue<>();
		WebSocketSession alice = connect(aliceInbox);
		assertThat(aliceInbox.poll(5, TimeUnit.SECONDS)).contains("들어왔어요");
		WebSocketSession bob = connect(bobInbox);
		assertThat(bobInbox.poll(5, TimeUnit.SECONDS)).contains("들어왔어요");

		alice.sendMessage(new TextMessage("안녕 밥!"));
		String received;
		do {
			received = bobInbox.poll(5, TimeUnit.SECONDS);
		} while (received != null && !received.contains("안녕 밥!"));
		assertThat(received).contains("💬").contains("안녕 밥!");
		alice.close();
		bob.close();
	}
}
