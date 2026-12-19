package com.example.demo.network;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

/**
 * ===== 네트워크 4장: UDP — 연결 없이 편지 던지기 =====
 *
 * ▶ ./gradlew -q runNet -Pdemo=NetCh04Udp
 *
 * TCP: 전화 — 먼저 연결하고, 순서·도착을 보장
 * UDP: 엽서 — 주소 적어서 던지면 끝. 빠르지만 순서·도착 보장 없음
 *      (DNS 질문, 게임 위치 정보, 영상 통화처럼 "조금 빠져도 빠른 게 중요" 할 때)
 */
public class NetCh04Udp {

	public static void main(String[] args) throws Exception {
		try (DatagramSocket receiver = new DatagramSocket(0);   // 받는 쪽 (빈 포트)
				DatagramSocket sender = new DatagramSocket()) {
			int port = receiver.getLocalPort();
			receiver.setSoTimeout(2000);                         // 2초 기다려도 안 오면 포기 (UDP 는 안 올 수도 있으니까)

			for (String text : new String[] {"엽서1", "엽서2", "엽서3"}) {
				byte[] data = text.getBytes(StandardCharsets.UTF_8);
				sender.send(new DatagramPacket(data, data.length, InetAddress.getLoopbackAddress(), port));
				System.out.println("📮 보냄: " + text + " (연결 과정 없이 바로!)");
			}

			byte[] buffer = new byte[1024];
			for (int i = 0; i < 3; i++) {
				DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
				receiver.receive(packet);
				System.out.println("📬 받음: " + new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8)
						+ "  ← 보낸 곳 " + packet.getSocketAddress());
			}
		}
		System.out.println("\n💡 내 컴퓨터 안(루프백)이라 다 도착했지만, 인터넷에서는 빠지거나 순서가 바뀔 수 있어요.");
	}
}
