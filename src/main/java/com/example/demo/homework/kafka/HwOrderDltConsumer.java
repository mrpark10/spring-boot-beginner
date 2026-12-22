package com.example.demo.homework.kafka;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/*
 * 메시지 큐와 Kafka 과제 4번 (6장) — DLT 로 간 주문의 orderId 를 기억하기
 *   onDeadLetter 에서 rejected 에 order.orderId() 를 넣으세요
 */
@Component
@Profile("kafka")
public class HwOrderDltConsumer {

	private final List<String> rejected = new CopyOnWriteArrayList<>();

	@KafkaListener(topics = HwOrderProducer.TOPIC + "-dlt", groupId = "hw-orders-dlt",
			properties = "spring.json.value.default.type=com.example.demo.homework.kafka.HwOrder")
	public void onDeadLetter(HwOrder order) {
		// TODO 4번
	}

	public List<String> rejected() {
		return List.copyOf(rejected);
	}
}
