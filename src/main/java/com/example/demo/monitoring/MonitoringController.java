package com.example.demo.monitoring;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.micrometer.observation.ObservationRegistry;

/**
 * ===== 모니터링과 로그 과정 실습 API =====
 *
 *  GET  /monitoring/log                       2장  로그 레벨별로 찍어 보기
 *  GET  /monitoring/work?ms=200&failRate=0.2  6·7장 느리거나 가끔 실패하는 작업 (Timer, 5xx 비율)
 *  POST /monitoring/loans?result=success      6장  Counter (result=success|no_stock|limit)
 *  POST /monitoring/queue?add=500 / ?drain=true  5·6장 Gauge 와 헬스 체크
 *  GET  /monitoring/chain                      10장 나 → 나(/monitoring/work) 호출 = 분산 추적 두 구간
 */
@RestController
@RequestMapping("/monitoring")
public class MonitoringController {

	private static final Logger log = LoggerFactory.getLogger(MonitoringController.class);

	private final LibraryMetrics metrics;
	private final RestClient restClient;

	public MonitoringController(LibraryMetrics metrics, ObservationRegistry observationRegistry) {
		this.metrics = metrics;
		// observationRegistry 를 붙여야 나가는 요청에도 추적 정보(traceparent 헤더)가 실려요 (10장)
		this.restClient = RestClient.builder().observationRegistry(observationRegistry).build();
	}

	@GetMapping("/log")
	public Map<String, Object> logLevels(@RequestParam(defaultValue = "철수") String user) {
		log.trace("TRACE — 아주 자세한 흐름 (보통 꺼져 있어요)");
		log.debug("DEBUG — 개발할 때 보는 값: user={}", user);
		log.info("INFO  — 일어난 일: {} 님이 로그 실습을 호출", user);
		log.warn("WARN  — 이상하지만 동작은 함: 남은 재고가 1권");
		try {
			Integer.parseInt("숫자아님");
		} catch (NumberFormatException e) {
			log.error("ERROR — 처리 실패: 재고 숫자 변환 실패 (user={})", user, e);   // 마지막 인자에 예외 → 스택 트레이스까지
		}
		Map<String, Object> enabled = new LinkedHashMap<>();
		enabled.put("requestId", MDC.get(RequestIdFilter.MDC_KEY));
		enabled.put("trace", log.isTraceEnabled());
		enabled.put("debug", log.isDebugEnabled());
		enabled.put("info", log.isInfoEnabled());
		return enabled;
	}

	@GetMapping("/work")
	public Map<String, Object> work(@RequestParam(defaultValue = "100") int ms,
			@RequestParam(defaultValue = "0") double failRate) {
		return metrics.timeWork(() -> {
			int took = ms / 2 + ThreadLocalRandom.current().nextInt(Math.max(ms, 1));   // ms 의 0.5 ~ 1.5배
			sleep(took);
			if (ThreadLocalRandom.current().nextDouble() < failRate) {
				log.error("작업 실패 (took={}ms)", took);
				throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "작업 실패 흉내");
			}
			log.info("작업 완료 took={}ms", took);
			return Map.of("tookMs", took);
		});
	}

	@PostMapping("/loans")
	public Map<String, Object> loan(@RequestParam(defaultValue = "success") String result) {
		if (!result.equals("success") && !result.equals("no_stock") && !result.equals("limit")) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "result 는 success|no_stock|limit");
		}
		metrics.loan(result);
		log.info("대출 시도 result={}", result);
		return Map.of("result", result);
	}

	@PostMapping("/queue")
	public Map<String, Object> queue(@RequestParam(defaultValue = "0") int add,
			@RequestParam(defaultValue = "false") boolean drain) {
		if (drain) {
			return Map.of("drained", metrics.drain(), "size", 0);
		}
		return Map.of("size", metrics.enqueue(add));
	}

	@GetMapping("/chain")
	public Map<String, Object> chain() {
		log.info("chain 시작 — 이제 /monitoring/work 를 HTTP 로 부를게요");
		String base = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
		String body = restClient.get().uri(base + "/monitoring/work?ms=50").retrieve().body(String.class);
		log.info("chain 끝");
		return Map.of("downstream", body);
	}

	private static void sleep(int ms) {
		try {
			Thread.sleep(ms);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
	}
}
