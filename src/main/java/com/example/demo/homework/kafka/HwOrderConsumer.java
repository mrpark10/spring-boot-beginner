package com.example.demo.homework.kafka;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/*
 * 메시지 큐와 Kafka 과제 2~3번 — "hw.orders" 를 받아서 회원별 주문 합계 내기
 *
 * 2번 (5장) onOrder 에서 회원별 금액 합계를 쌓고, total(memberId) 로 돌려주기 (없으면 0)
 * 3번 (7장) 같은 orderId 가 두 번 와도 한 번만 더하기 (멱등성)
 *           ⚠️ 동시에 여러 스레드가 부를 수 있어요 — ConcurrentHashMap.newKeySet() 의 add() 가 true 일 때만 처리하면 안전
 * 4번 (6장) amount 가 0 이하면 IllegalArgumentException 을 던지기
 *           → 이 프로젝트의 KafkaErrorConfig 가 재시도 없이 "hw.orders-dlt" 로 보내 줘요 (HwOrderDltConsumer 도 채우세요)
 *
 * (properties 줄은 그대로: 이 리스너는 받은 JSON 을 LoanEvent 가 아니라 HwOrder 로 읽어요)
 */
@Component
@Profile("kafka")
public class HwOrderConsumer {

	private final Map<Long, Integer> totals = new ConcurrentHashMap<>();

	@KafkaListener(topics = HwOrderProducer.TOPIC, groupId = "hw-orders",
			properties = "spring.json.value.default.type=com.example.demo.homework.kafka.HwOrder")
	public void onOrder(HwOrder order) {
		// TODO 2번, 3번, 4번
	}

	public int total(long memberId) {
		return totals.getOrDefault(memberId, 0);
	}
}
