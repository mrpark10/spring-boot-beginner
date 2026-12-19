package com.example.demo.network;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.URI;
import java.util.Collections;

/**
 * ===== 네트워크 3장: IP 주소 · 포트 · URL 뜯어보기 =====
 *
 * ▶ ./gradlew -q runNet -Pdemo=NetCh03Address
 */
public class NetCh03Address {

	public static void main(String[] args) throws Exception {
		// 1) 내 컴퓨터 자신을 가리키는 주소 (루프백)
		InetAddress loopback = InetAddress.getLoopbackAddress();
		System.out.println("1) 루프백: " + loopback.getHostName() + " = " + loopback.getHostAddress()
				+ "  ← localhost, 내 컴퓨터 안에서만 통하는 주소");

		// 2) 내 컴퓨터의 네트워크 카드(인터페이스)와 IP
		System.out.println("2) 내 네트워크 카드들:");
		for (NetworkInterface nic : Collections.list(NetworkInterface.getNetworkInterfaces())) {
			if (!nic.isUp()) {
				continue;
			}
			for (InetAddress address : Collections.list(nic.getInetAddresses())) {
				if (address instanceof Inet4Address) {
					String kind = address.isLoopbackAddress() ? "루프백"
							: address.isSiteLocalAddress() ? "사설 IP (공유기 안에서만 통함)" : "공인 IP";
					System.out.printf("   %-8s %-16s %s%n", nic.getName(), address.getHostAddress(), kind);
				}
			}
		}

		// 3) 사설 IP 판별 — 이 세 범위는 인터넷에서 직접 못 와요 (공유기가 NAT 로 바꿔 줘요)
		for (String ip : new String[] {"10.0.0.5", "172.16.3.1", "192.168.0.10", "8.8.8.8", "127.0.0.1"}) {
			InetAddress a = InetAddress.getByName(ip);   // 숫자 IP 는 DNS 를 안 물어봐요
			System.out.printf("3) %-14s 사설? %-5s 루프백? %s%n", ip, a.isSiteLocalAddress(), a.isLoopbackAddress());
		}

		// 4) URL 을 조각내기
		URI uri = URI.create("https://library.example.com:8443/books/7?sort=price&page=2#review");
		System.out.println("4) URL 조각:");
		System.out.println("   scheme(규칙) = " + uri.getScheme() + "   → https 면 기본 포트 443");
		System.out.println("   host(집 주소) = " + uri.getHost() + "   → DNS 로 IP 를 찾아요 (5장)");
		System.out.println("   port(방 번호) = " + uri.getPort() + "   → 안 적으면 http=80, https=443");
		System.out.println("   path(경로)   = " + uri.getPath());
		System.out.println("   query(조건)  = " + uri.getQuery() + "   → 스프링 @RequestParam");
		System.out.println("   fragment     = " + uri.getFragment() + "   → # 뒤는 서버로 안 가요! (브라우저만 씀)");
	}
}
