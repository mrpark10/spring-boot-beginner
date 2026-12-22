package com.example.demo.design;

import java.net.URI;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/**
 * ===== 시스템 설계 4장: 아주 작은 URL 단축기 =====
 *
 *  POST /design/urls      {"url":"https://..."}  → {"code":"...","shortUrl":"..."}
 *  GET  /design/urls/{code}                       → 302 Location: 원래 주소
 *
 * 연습용이라 메모리(Map)에 저장. 실제 설계(DB, 캐시, 같은 URL 재사용 등)는 4장 문서에서.
 */
@RestController
@RequestMapping("/design/urls")
public class UrlShortenerController {

	public record ShortenRequest(String url) {
	}

	private final SnowflakeIdGenerator idGenerator = new SnowflakeIdGenerator(1);
	private final Map<String, String> store = new ConcurrentHashMap<>();
	private final TokenBucket createLimit = new TokenBucket(10, 1);     // 전체 생성은 초당 1개, 몰려도 10개까지 (5장)

	@PostMapping
	public ResponseEntity<Map<String, String>> shorten(@RequestBody ShortenRequest request) {
		if (request.url() == null || !(request.url().startsWith("http://") || request.url().startsWith("https://"))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "http:// 또는 https:// 주소만 돼요");
		}
		if (!createLimit.tryConsume()) {
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "너무 많이 만들고 있어요. 잠시 뒤에");
		}
		String code = Base62.encode(idGenerator.nextId());
		store.put(code, request.url());
		return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("code", code, "shortUrl", "/design/urls/" + code));
	}

	@GetMapping("/{code}")
	public ResponseEntity<Void> redirect(@PathVariable String code) {
		String url = store.get(code);
		if (url == null) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "없는 짧은 주소예요");
		}
		return ResponseEntity.status(HttpStatus.FOUND).location(URI.create(url)).build();   // 302 — 4장에서 301 과 비교
	}
}
