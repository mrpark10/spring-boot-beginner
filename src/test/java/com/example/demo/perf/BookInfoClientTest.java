package com.example.demo.perf;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import com.example.demo.perf.BookInfoClient.BookInfo;
import com.example.demo.perf.BookInfoClient.BookInfoUnavailableException;
import com.example.demo.perf.BookInfoClient.BookNotFoundException;

/**
 * ===== 테스트와 JPA 성능 6장: 외부 API 는 가짜 서버로 =====
 *
 * MockRestServiceServer = RestClient 가 진짜 네트워크로 나가는 대신 "미리 정한 응답" 을 받게 해요.
 * 성공, 404, 서버 고장(500) 같은 상황을 마음대로 만들 수 있어요.
 */
class BookInfoClientTest {

	MockRestServiceServer server;
	BookInfoClient client;

	@BeforeEach
	void setUp() {
		RestClient.Builder builder = RestClient.builder().baseUrl("http://book-info.test");
		server = MockRestServiceServer.bindTo(builder).build();     // build() 하기 전에 붙여야 해요
		client = new BookInfoClient(builder.build());
	}

	@Test
	void 성공() {
		server.expect(requestTo("http://book-info.test/books/9788966262472"))
				.andExpect(method(HttpMethod.GET))
				.andRespond(withSuccess("{\"isbn\":\"9788966262472\",\"title\":\"클린 코드\",\"pages\":584}", MediaType.APPLICATION_JSON));

		BookInfo info = client.find("9788966262472");

		assertThat(info.title()).isEqualTo("클린 코드");
		assertThat(info.pages()).isEqualTo(584);
		server.verify();                                             // 정말로 한 번 불렸나
	}

	@Test
	void 없으면_BookNotFoundException() {
		server.expect(requestTo("http://book-info.test/books/000")).andRespond(withStatus(HttpStatus.NOT_FOUND));
		assertThatThrownBy(() -> client.find("000")).isInstanceOf(BookNotFoundException.class);
	}

	@Test
	void 상대_서버가_고장나면_BookInfoUnavailableException() {
		server.expect(requestTo("http://book-info.test/books/123")).andRespond(withServerError());
		assertThatThrownBy(() -> client.find("123"))
				.isInstanceOf(BookInfoUnavailableException.class)
				.hasMessageContaining("500");
	}
}
