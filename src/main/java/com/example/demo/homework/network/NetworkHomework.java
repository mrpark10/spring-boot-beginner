package com.example.demo.homework.network;

import java.util.Map;

/*
 * ===== 네트워크 과제 =====  (네트워크/ 각 장 연습문제)
 *
 * 각 메서드의 throw new UnsupportedOperationException(...) 줄을 지우고 직접 채우세요.
 * 네트워크 지식을 "코드로" 확인하는 문제예요. 서버를 켤 필요 없어요.
 *
 * ▶ 채점: ./gradlew homework -Phw=network
 *
 * ------------------------------------------------------------------
 * 1번~7번: 아래 메서드들 (설명은 각 메서드 위에)
 * 8번. EchoHomework.java — 진짜 TCP 서버 만들기
 * 9번. (글로 답하기) 브라우저 주소창에 https://library.example.com/books 를 치고 엔터를 누르면
 *      무슨 일이 순서대로 일어날까요? DNS, TCP, TLS, HTTP 를 넣어서 5줄로.
 *      답:
 * ------------------------------------------------------------------
 */
public class NetworkHomework {

	/**
	 * 1번 (3장) 사설 IPv4 주소인지 판별하기. 루프백(127.x.x.x)도 true 로 쳐요.
	 *   사설 범위: 10.0.0.0 ~ 10.255.255.255 / 172.16.0.0 ~ 172.31.255.255 / 192.168.0.0 ~ 192.168.255.255
	 *   예) "192.168.0.10" → true, "172.32.0.1" → false, "8.8.8.8" → false
	 *   (InetAddress 를 쓰지 말고 숫자를 직접 나눠서 해 보세요: ip.split("\\."))
	 */
	public static boolean isPrivateIpv4(String ip) {
		throw new UnsupportedOperationException("TODO 1번");
	}

	/** 2번 (6장) 요청 줄 조각 */
	public record RequestLine(String method, String path, String query, String version) {
	}

	/**
	 * 2번 (6장) HTTP 요청 첫 줄 뜯어보기
	 *   "GET /books?page=2&size=5 HTTP/1.1" → RequestLine("GET", "/books", "page=2&size=5", "HTTP/1.1")
	 *   "DELETE /books/7 HTTP/1.1"          → RequestLine("DELETE", "/books/7", null, "HTTP/1.1")   (물음표 없으면 null)
	 *   모양이 이상하면(칸이 3개가 아니면) IllegalArgumentException
	 */
	public static RequestLine parseRequestLine(String line) {
		throw new UnsupportedOperationException("TODO 2번");
	}

	/**
	 * 3번 (6장) 상태코드 분류
	 *   1xx → "정보", 2xx → "성공", 3xx → "리다이렉트", 4xx → "클라이언트 오류", 5xx → "서버 오류"
	 *   그 밖(99, 600 등) → IllegalArgumentException
	 */
	public static String statusCategory(int status) {
		throw new UnsupportedOperationException("TODO 3번");
	}

	/**
	 * 4번 (6장) HTTP 응답 글자 만들기 (줄바꿈은 반드시 \r\n)
	 *   buildResponse(200, "OK", "안녕") →
	 *   "HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=UTF-8\r\nContent-Length: 6\r\n\r\n안녕"
	 *   ⚠️ Content-Length 는 글자 수가 아니라 UTF-8 "바이트" 수! (한글 한 글자 = 3바이트)
	 */
	public static String buildResponse(int status, String reason, String body) {
		throw new UnsupportedOperationException("TODO 4번");
	}

	/**
	 * 5번 (3장) CIDR 범위 안에 있는 IP 인지
	 *   cidrContains("192.168.0.0/24", "192.168.0.77") → true   (/24 = 앞 24비트가 같으면 같은 동네)
	 *   cidrContains("192.168.0.0/24", "192.168.1.5")  → false
	 *   cidrContains("10.0.0.0/8", "10.20.30.40")      → true
	 *   cidrContains("0.0.0.0/0", "8.8.8.8")           → true   (/0 = 전부 — AWS 보안 그룹의 "어디서나")
	 *   (힌트: IP 4조각을 32비트 숫자 하나로 → (a << 24) | (b << 16) | (c << 8) | d)
	 */
	public static boolean cidrContains(String cidr, String ip) {
		throw new UnsupportedOperationException("TODO 5번");
	}

	/**
	 * 6번 (8장) Cookie 헤더 값을 Map 으로
	 *   "JSESSIONID=ABC123; theme=dark; lang=ko" → {JSESSIONID=ABC123, theme=dark, lang=ko}
	 *   빈 문자열이나 null → 빈 Map.  "=" 이 없는 조각은 무시
	 */
	public static Map<String, String> parseCookies(String header) {
		throw new UnsupportedOperationException("TODO 6번");
	}

	/**
	 * 7번 (4장) 기본 포트 알려 주기
	 *   "http" → 80, "https" → 443, "ws" → 80, "wss" → 443, "ssh" → 22, "mysql" → 3306
	 *   대소문자 상관없이 ("HTTPS" → 443). 모르는 것 → -1
	 */
	public static int defaultPort(String scheme) {
		throw new UnsupportedOperationException("TODO 7번");
	}
}
