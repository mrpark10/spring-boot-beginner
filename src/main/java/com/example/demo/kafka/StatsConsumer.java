package com.example.demo.kafka;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * ===== 메시지 큐와 Kafka 5장: 통계 내는 쪽 (그룹 "stats") =====
 * 알림과 그룹이 다르니까 같은 메시지를 "따로 한 번씩" 받아요 — 보내는 쪽은 이 Consumer 가 있는지도 몰라요.
 */
@Component
@Profile("kafka")
public class StatsConsumer {

	private final Map<Long, Integer> borrowsPerBook = new ConcurrentHashMap<>();

	@KafkaListener(topics = KafkaTopics.LOAN_EVENTS, groupId = "stats")
	public void onLoanEvent(LoanEvent event) {
		if (event.type() == LoanEvent.Type.BORROWED) {
			borrowsPerBook.merge(event.bookId(), 1, Integer::sum);
		}
	}

	public Map<Long, Integer> borrowsPerBook() {
		return new TreeMap<>(borrowsPerBook);
	}

	public void reset() {
		borrowsPerBook.clear();
	}
}
