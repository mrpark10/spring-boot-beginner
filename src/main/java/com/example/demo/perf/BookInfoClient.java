package com.example.demo.perf;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

/*
 * ===== 테스트와 JPA 성능 6장: 외부 API 를 부르는 코드 =====
 *
 * "ISBN 으로 책 정보 가져오기" 같은 외부 서버 호출. 테스트에서 진짜 서버를 부르면
 *   - 느리고, 그 서버가 죽으면 내 테스트도 실패하고, 돈이 드는 API 도 있어요
 * → 테스트에서는 MockRestServiceServer 로 "가짜 응답" 을 정해 줘요 (BookInfoClientTest)
 *
 * 타임아웃은 꼭! (네트워크 12장)
 */
@Component
public class BookInfoClient {

	private final RestClient restClient;

	@Autowired   // 생성자가 두 개라 스프링에게 "이걸 써요" 라고 알려 줘요
	public BookInfoClient(@Value("${perf.book-info.base-url:https://book-info.example.com}") String baseUrl) {
		SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Duration.ofSeconds(2));
		factory.setReadTimeout(Duration.ofSeconds(3));
		this.restClient = RestClient.builder().baseUrl(baseUrl).requestFactory(factory).build();
	}

	/* 테스트에서 가짜 서버(MockRestServiceServer)를 붙인 RestClient 를 넣는 생성자 */
	BookInfoClient(RestClient restClient) {
		this.restClient = restClient;
	}

	public record BookInfo(String isbn, String title, int pages) {
	}

	/** 없으면 null, 상대 서버 고장(5xx)이면 BookInfoUnavailableException */
	public BookInfo find(String isbn) {
		return restClient.get()
				.uri("/books/{isbn}", isbn)
				.retrieve()
				.onStatus(status -> status.value() == 404, (req, res) -> {
					throw new BookNotFoundException(isbn);
				})
				.onStatus(HttpStatusCode::is5xxServerError, (req, res) -> {
					throw new BookInfoUnavailableException("책 정보 서버가 응답하지 않아요: " + res.getStatusCode());
				})
				.body(BookInfo.class);
	}

	public static class BookNotFoundException extends RuntimeException {
		public BookNotFoundException(String isbn) {
			super(isbn + " 책 정보가 없어요");
		}
	}

	public static class BookInfoUnavailableException extends RuntimeException {
		public BookInfoUnavailableException(String message) {
			super(message);
		}
	}
}
