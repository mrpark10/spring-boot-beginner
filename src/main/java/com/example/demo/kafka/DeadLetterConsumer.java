package com.example.demo.kafka;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

/** 6장: DLT 에 쌓인 메시지 보기 — 실무에선 알림을 보내고, 고친 뒤 원래 토픽으로 다시 보내요 */
@Component
@Profile("kafka")
public class DeadLetterConsumer {

	private static final Logger log = LoggerFactory.getLogger(DeadLetterConsumer.class);

	public record DeadLetter(LoanEvent event, String reason) {
	}

	private final List<DeadLetter> deadLetters = new CopyOnWriteArrayList<>();

	@KafkaListener(topics = KafkaTopics.LOAN_EVENTS_DLT, groupId = "dlt-viewer")
	public void onDeadLetter(LoanEvent event, @Header(KafkaHeaders.DLT_EXCEPTION_MESSAGE) String reason) {
		log.error("DLT 도착 eventId={} reason={}", event.eventId(), reason);
		deadLetters.add(new DeadLetter(event, reason));
	}

	public List<DeadLetter> deadLetters() {
		return List.copyOf(deadLetters);
	}

	public void reset() {
		deadLetters.clear();
	}
}
