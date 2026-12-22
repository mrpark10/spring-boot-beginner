package com.example.demo.homework.kafka;

import java.util.concurrent.CompletableFuture;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

/*
 * ===== 메시지 큐와 Kafka 과제 =====  (메시지큐와Kafka/ 각 장 연습문제)
 *
 * ▶ 채점: ./gradlew homework -Phw=kafka   (도커가 켜져 있어야 해요 — 채점기가 진짜 Kafka 를 띄워요)
 *
 * 1번 (4장) send(order): 토픽 "hw.orders" 에 보내기
 *      - 키는 회원 번호(memberId)를 글자로 → 같은 회원의 주문은 같은 파티션 (순서 보장)
 *      - kafkaTemplate.send(...) 의 결과(CompletableFuture)를 그대로 돌려주기
 */
@Component
@Profile("kafka")
public class HwOrderProducer {

	public static final String TOPIC = "hw.orders";

	private final KafkaTemplate<String, HwOrder> kafkaTemplate;

	public HwOrderProducer(KafkaTemplate<String, HwOrder> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;
	}

	public CompletableFuture<SendResult<String, HwOrder>> send(HwOrder order) {
		throw new UnsupportedOperationException("TODO 1번");
	}

	/** 토픽 준비 (그대로 두세요) */
	@Configuration
	@Profile("kafka")
	static class Topics {

		@Bean
		NewTopic hwOrders() {
			return TopicBuilder.name(TOPIC).partitions(3).replicas(1).build();
		}

		@Bean
		NewTopic hwOrdersDlt() {
			return TopicBuilder.name(TOPIC + "-dlt").partitions(1).replicas(1).build();
		}
	}
}
