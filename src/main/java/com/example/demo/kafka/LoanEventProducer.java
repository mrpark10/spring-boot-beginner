package com.example.demo.kafka;

import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

/**
 * ===== 메시지 큐와 Kafka 4장: 보내는 쪽 (Producer) =====
 * 키 = 회원 번호 → 같은 회원의 사건은 항상 같은 파티션 → 순서가 지켜져요 (빌림 → 반납 순서가 뒤바뀌지 않게)
 */
@Component
@Profile("kafka")
public class LoanEventProducer {

	private static final Logger log = LoggerFactory.getLogger(LoanEventProducer.class);

	private final KafkaTemplate<String, LoanEvent> kafkaTemplate;

	public LoanEventProducer(KafkaTemplate<String, LoanEvent> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	public CompletableFuture<SendResult<String, LoanEvent>> send(LoanEvent event) {
		return kafkaTemplate.send(KafkaTopics.LOAN_EVENTS, String.valueOf(event.memberId()), event)
				.whenComplete((result, ex) -> {
					if (ex != null) {
						log.error("보내기 실패 eventId={}", event.eventId(), ex);
					} else {
						log.info("보냄 eventId={} partition={} offset={}", event.eventId(),
								result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
					}
				});
	}
}
