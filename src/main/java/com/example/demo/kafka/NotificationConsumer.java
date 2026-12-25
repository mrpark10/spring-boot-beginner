package com.example.demo.kafka;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/**
 * ===== 메시지 큐와 Kafka 5·6·7장: 알림 보내는 쪽 (Consumer, 그룹 "notification") =====
 *
 *  - 13번 회원은 메일 주소가 망가졌다고 치고 항상 실패 → 재시도 2번 → DLT (6장)
 *  - bookId 가 0 이하면 잘못된 데이터 → 재시도 없이 바로 DLT (6장)
 *  - 같은 eventId 가 또 오면 무시 (7장 멱등성) — 연습이라 메모리에 기억, 실무는 DB 유니크 키로
 */
@Component
@Profile("kafka")
public class NotificationConsumer {

	private static final Logger log = LoggerFactory.getLogger(NotificationConsumer.class);
	static final long BROKEN_MEMBER = 13L;

	private final Set<String> processedEventIds = ConcurrentHashMap.newKeySet();
	private final List<String> sent = new CopyOnWriteArrayList<>();
	private final AtomicInteger attempts = new AtomicInteger();
	// 사건별 시도 횟수 — 테스트가 '내가 보낸 사건' 만 세려고 (앞 테스트의 늦은 메시지와 섞이지 않게, 9장)
	private final Map<String, AtomicInteger> attemptsByEvent = new ConcurrentHashMap<>();

	@KafkaListener(topics = KafkaTopics.LOAN_EVENTS, groupId = "notification")
	public void onLoanEvent(LoanEvent event, @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
			@Header(KafkaHeaders.OFFSET) long offset) {
		attempts.incrementAndGet();
		attemptsByEvent.computeIfAbsent(event.eventId(), id -> new AtomicInteger()).incrementAndGet();
		if (event.bookId() <= 0) {
			throw new IllegalArgumentException("잘못된 bookId: " + event.bookId());
		}
		if (event.memberId() == BROKEN_MEMBER) {
			log.warn("알림 실패 (다시 시도될 거예요) eventId={}", event.eventId());
			throw new IllegalStateException("메일 서버가 " + BROKEN_MEMBER + "번 회원 주소를 거절했어요");
		}
		if (!processedEventIds.add(event.eventId())) {
			log.info("이미 처리한 사건이라 건너뜀 eventId={}", event.eventId());
			return;
		}
		String message = event.memberId() + "번 회원님, " + event.bookId() + "번 책 " + (event.type() == LoanEvent.Type.BORROWED ? "대출" : "반납") + " 완료";
		sent.add(message);
		log.info("알림 보냄 partition={} offset={} : {}", partition, offset, message);
	}

	public List<String> sent() {
		return List.copyOf(sent);
	}

	public int attempts() {
		return attempts.get();
	}

	public int attemptsFor(String eventId) {
		AtomicInteger n = attemptsByEvent.get(eventId);
		return n == null ? 0 : n.get();
	}

	public void reset() {
		sent.clear();
		processedEventIds.clear();
		attempts.set(0);
		attemptsByEvent.clear();
	}
}
