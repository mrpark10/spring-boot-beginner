package com.example.demo.homework.network;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.example.demo.homework.network.NetworkHomework.RequestLine;

@Tag("homework")
@DisplayName("네트워크 과제")
class NetworkHomeworkGrader {

	@Test
	@DisplayName("1번: 사설 IP 판별")
	void privateIp() {
		assertThat(NetworkHomework.isPrivateIpv4("10.1.2.3")).as("10.1.2.3").isTrue();
		assertThat(NetworkHomework.isPrivateIpv4("172.16.0.1")).as("172.16.0.1").isTrue();
		assertThat(NetworkHomework.isPrivateIpv4("172.31.255.255")).as("172.31.255.255").isTrue();
		assertThat(NetworkHomework.isPrivateIpv4("192.168.0.10")).as("192.168.0.10").isTrue();
		assertThat(NetworkHomework.isPrivateIpv4("127.0.0.1")).as("127.0.0.1").isTrue();
		assertThat(NetworkHomework.isPrivateIpv4("172.32.0.1")).as("172.32.0.1").isFalse();
		assertThat(NetworkHomework.isPrivateIpv4("172.15.0.1")).as("172.15.0.1").isFalse();
		assertThat(NetworkHomework.isPrivateIpv4("192.169.0.1")).as("192.169.0.1").isFalse();
		assertThat(NetworkHomework.isPrivateIpv4("8.8.8.8")).as("8.8.8.8").isFalse();
	}

	@Test
	@DisplayName("2번: 요청 줄 뜯어보기")
	void requestLine() {
		assertThat(NetworkHomework.parseRequestLine("GET /books?page=2&size=5 HTTP/1.1"))
				.isEqualTo(new RequestLine("GET", "/books", "page=2&size=5", "HTTP/1.1"));
		assertThat(NetworkHomework.parseRequestLine("DELETE /books/7 HTTP/1.1"))
				.isEqualTo(new RequestLine("DELETE", "/books/7", null, "HTTP/1.1"));
		assertThatThrownBy(() -> NetworkHomework.parseRequestLine("GET /books"))
				.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("3번: 상태코드 분류")
	void statusCategory() {
		assertThat(NetworkHomework.statusCategory(101)).isEqualTo("정보");
		assertThat(NetworkHomework.statusCategory(204)).isEqualTo("성공");
		assertThat(NetworkHomework.statusCategory(301)).isEqualTo("리다이렉트");
		assertThat(NetworkHomework.statusCategory(404)).isEqualTo("클라이언트 오류");
		assertThat(NetworkHomework.statusCategory(503)).isEqualTo("서버 오류");
		assertThatThrownBy(() -> NetworkHomework.statusCategory(600)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> NetworkHomework.statusCategory(99)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	@DisplayName("4번: HTTP 응답 글자 (Content-Length 는 바이트 수)")
	void buildResponse() {
		assertThat(NetworkHomework.buildResponse(200, "OK", "안녕")).isEqualTo(
				"HTTP/1.1 200 OK\r\nContent-Type: text/plain; charset=UTF-8\r\nContent-Length: 6\r\n\r\n안녕");
		assertThat(NetworkHomework.buildResponse(404, "Not Found", "no")).isEqualTo(
				"HTTP/1.1 404 Not Found\r\nContent-Type: text/plain; charset=UTF-8\r\nContent-Length: 2\r\n\r\nno");
	}

	@Test
	@DisplayName("5번: CIDR 범위")
	void cidr() {
		assertThat(NetworkHomework.cidrContains("192.168.0.0/24", "192.168.0.77")).isTrue();
		assertThat(NetworkHomework.cidrContains("192.168.0.0/24", "192.168.1.5")).isFalse();
		assertThat(NetworkHomework.cidrContains("10.0.0.0/8", "10.20.30.40")).isTrue();
		assertThat(NetworkHomework.cidrContains("10.0.0.0/16", "10.1.0.1")).isFalse();
		assertThat(NetworkHomework.cidrContains("172.31.0.0/16", "172.31.200.9")).isTrue();
		assertThat(NetworkHomework.cidrContains("0.0.0.0/0", "8.8.8.8")).isTrue();
		assertThat(NetworkHomework.cidrContains("203.0.113.5/32", "203.0.113.5")).isTrue();
		assertThat(NetworkHomework.cidrContains("203.0.113.5/32", "203.0.113.6")).isFalse();
	}

	@Test
	@DisplayName("6번: 쿠키 헤더 → Map")
	void cookies() {
		assertThat(NetworkHomework.parseCookies("JSESSIONID=ABC123; theme=dark; lang=ko"))
				.isEqualTo(Map.of("JSESSIONID", "ABC123", "theme", "dark", "lang", "ko"));
		assertThat(NetworkHomework.parseCookies("")).isEmpty();
		assertThat(NetworkHomework.parseCookies(null)).isEmpty();
		assertThat(NetworkHomework.parseCookies("a=1;broken; b=2")).isEqualTo(Map.of("a", "1", "b", "2"));
	}

	@Test
	@DisplayName("7번: 기본 포트")
	void defaultPort() {
		assertThat(NetworkHomework.defaultPort("http")).isEqualTo(80);
		assertThat(NetworkHomework.defaultPort("HTTPS")).isEqualTo(443);
		assertThat(NetworkHomework.defaultPort("ws")).isEqualTo(80);
		assertThat(NetworkHomework.defaultPort("wss")).isEqualTo(443);
		assertThat(NetworkHomework.defaultPort("ssh")).isEqualTo(22);
		assertThat(NetworkHomework.defaultPort("mysql")).isEqualTo(3306);
		assertThat(NetworkHomework.defaultPort("gopher")).isEqualTo(-1);
	}

	@Test
	@DisplayName("8번: 대문자 메아리 TCP 서버")
	void echoServer() throws Exception {
		try (ServerSocket server = new ServerSocket(0)) {
			CompletableFuture<Void> running = CompletableFuture.runAsync(() -> {
				try {
					EchoHomework.handleOneClient(server);
				} catch (Exception e) {
					throw new RuntimeException(e);
				}
			});
			try (Socket client = new Socket("127.0.0.1", server.getLocalPort())) {
				client.setSoTimeout(3000);
				PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8);
				BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
				out.println("hello");
				assertThat(in.readLine()).isEqualTo("HELLO");
				out.println("Tcp 한글도 OK");
				assertThat(in.readLine()).isEqualTo("TCP 한글도 OK");
				out.println("QUIT");
				assertThat(in.readLine()).isEqualTo("BYE");
				assertThat(in.readLine()).as("BYE 뒤에는 연결이 닫혀야 해요").isNull();
			}
			running.get(3, TimeUnit.SECONDS);
		}
	}
}
