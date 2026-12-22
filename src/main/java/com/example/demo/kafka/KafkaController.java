package com.example.demo.kafka;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.lesson9.LoanRequest;
import com.example.demo.lesson9.LoanResponse;

import jakarta.validation.Valid;

/**
 * ===== 메시지 큐와 Kafka 과정 실습 API (kafka 프로필) =====
 *
 *  POST /kafka/events?type=BORROWED&memberId=1&bookId=3   사건 보내기 (4장)
 *  POST /kafka/events/duplicate?memberId=1&bookId=3       같은 사건을 두 번 보내기 (7장 멱등성)
 *  GET  /kafka/status                                     알림·통계·DLT 결과 보기
 *  POST /kafka/outbox/borrow   {"memberId":1,"bookId":3}  대출 + outbox (8장)
 *  DELETE /kafka/status                                   결과 지우기
 */
@RestController
@RequestMapping("/kafka")
@Profile("kafka")
public class KafkaController {

	private final LoanEventProducer producer;
	private final NotificationConsumer notification;
	private final StatsConsumer stats;
	private final DeadLetterConsumer deadLetters;
	private final OutboxService outboxService;

	public KafkaController(LoanEventProducer producer, NotificationConsumer notification, StatsConsumer stats,
			DeadLetterConsumer deadLetters, OutboxService outboxService) {
		this.producer = producer;
		this.notification = notification;
		this.stats = stats;
		this.deadLetters = deadLetters;
		this.outboxService = outboxService;
	}

	@PostMapping("/events")
	public Map<String, Object> send(@RequestParam(defaultValue = "BORROWED") LoanEvent.Type type,
			@RequestParam long memberId, @RequestParam long bookId) throws Exception {
		LoanEvent event = LoanEvent.of(type, memberId, bookId);
		var result = producer.send(event).get();          // 연습이라 결과를 기다려서 보여 줘요
		return Map.of("eventId", event.eventId(), "partition", result.getRecordMetadata().partition(),
				"offset", result.getRecordMetadata().offset());
	}

	@PostMapping("/events/duplicate")
	public Map<String, Object> sendTwice(@RequestParam long memberId, @RequestParam long bookId) throws Exception {
		LoanEvent event = LoanEvent.of(LoanEvent.Type.BORROWED, memberId, bookId);
		producer.send(event).get();
		producer.send(event).get();                       // 네트워크 재시도 등으로 같은 사건이 두 번 간 상황
		return Map.of("eventId", event.eventId(), "sentTimes", 2);
	}

	@GetMapping("/status")
	public Map<String, Object> status() {
		Map<String, Object> status = new LinkedHashMap<>();
		status.put("notifications", notification.sent());
		status.put("notificationAttempts", notification.attempts());
		status.put("borrowsPerBook", stats.borrowsPerBook());
		status.put("deadLetters", deadLetters.deadLetters().stream()
				.map(d -> d.event().memberId() + "번 회원/" + d.event().bookId() + "번 책: " + d.reason()).toList());
		status.put("outboxUnsent", outboxService.unsentCount());
		return status;
	}

	@DeleteMapping("/status")
	public void reset() {
		notification.reset();
		stats.reset();
		deadLetters.reset();
	}

	@PostMapping("/outbox/borrow")
	public LoanResponse outboxBorrow(@Valid @RequestBody LoanRequest request) {
		return outboxService.borrow(request);
	}
}
