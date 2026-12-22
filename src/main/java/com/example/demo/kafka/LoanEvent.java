package com.example.demo.kafka;

import java.time.Instant;
import java.util.UUID;

/**
 * ===== 메시지 큐와 Kafka 과정: 주고받는 "사건" =====
 * 이벤트 이름은 과거형 (BORROWED = "빌려졌다") — 이미 일어난 일을 알리는 거예요.
 * eventId 는 같은 사건이 두 번 도착했을 때 알아보는 번호 (7장 멱등성)
 */
public record LoanEvent(String eventId, Type type, long memberId, long bookId, Instant occurredAt) {

	public enum Type {
		BORROWED, RETURNED
	}

	public static LoanEvent of(Type type, long memberId, long bookId) {
		return new LoanEvent(UUID.randomUUID().toString(), type, memberId, bookId, Instant.now());
	}
}
