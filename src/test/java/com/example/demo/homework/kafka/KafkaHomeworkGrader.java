package com.example.demo.homework.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

@Tag("homework")
@DisplayName("메시지 큐와 Kafka 과제")
@Testcontainers(disabledWithoutDocker = true)
// 다른 테스트와 같은 메모리 DB(jdbc:h2:mem:demo)를 나눠 쓰지 않게 — 여기서 빌린 책이 다른 테스트의 재고를 바꾸지 않도록
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:kafka-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE")
@ActiveProfiles("kafka")
class KafkaHomeworkGrader {

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.0");

	@Autowired
	HwOrderProducer producer;
	@Autowired
	HwOrderConsumer consumer;
	@Autowired
	HwOrderDltConsumer dltConsumer;
	@Autowired
	KafkaTemplate<String, HwOrder> template;     // 2~4번은 1번과 상관없이 채점하려고 직접 보내요

	private static String id() {
		return UUID.randomUUID().toString();
	}

	private void sendDirect(HwOrder order) throws Exception {
		template.send(HwOrderProducer.TOPIC, String.valueOf(order.memberId()), order).get();
	}

	@Test
	@DisplayName("1번: hw.orders 로, 키는 회원 번호")
	void producer() throws Exception {
		String orderId = id();
		SendResult<String, HwOrder> a = producer.send(new HwOrder(orderId, 101, 5000)).get();
		SendResult<String, HwOrder> b = producer.send(new HwOrder(id(), 101, 7000)).get();

		assertThat(a.getRecordMetadata().topic()).isEqualTo("hw.orders");
		assertThat(a.getProducerRecord().key()).as("키").isEqualTo("101");
		assertThat(b.getRecordMetadata().partition()).as("같은 회원은 같은 파티션").isEqualTo(a.getRecordMetadata().partition());

		try (KafkaConsumer<String, String> raw = new KafkaConsumer<>(Map.of(
				ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, kafka.getBootstrapServers(),
				ConsumerConfig.GROUP_ID_CONFIG, "grader-" + id(),
				ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
				ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
				ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class))) {
			raw.subscribe(List.of("hw.orders"));
			List<String> values = new ArrayList<>();
			await().atMost(Duration.ofSeconds(10)).until(() -> {
				for (ConsumerRecord<String, String> r : raw.poll(Duration.ofMillis(500))) {
					values.add(r.value());
				}
				return values.stream().anyMatch(v -> v.contains(orderId));
			});
			assertThat(values.stream().filter(v -> v.contains(orderId)).findFirst().orElseThrow())
					.as("값은 JSON").contains("\"amount\":5000");
		}
	}

	@Test
	@DisplayName("2번: 회원별 합계")
	void total() throws Exception {
		sendDirect(new HwOrder(id(), 201, 3000));
		sendDirect(new HwOrder(id(), 201, 4500));
		sendDirect(new HwOrder(id(), 202, 1000));

		await().atMost(Duration.ofSeconds(8)).untilAsserted(() -> {
			assertThat(consumer.total(201)).isEqualTo(7500);
			assertThat(consumer.total(202)).isEqualTo(1000);
		});
		assertThat(consumer.total(999)).as("없는 회원은 0").isZero();
	}

	@Test
	@DisplayName("3번: 같은 orderId 는 한 번만")
	void idempotent() throws Exception {
		HwOrder order = new HwOrder(id(), 301, 2000);
		sendDirect(order);
		sendDirect(order);
		sendDirect(new HwOrder(id(), 301, 500));

		await().atMost(Duration.ofSeconds(8)).untilAsserted(() -> assertThat(consumer.total(301)).isEqualTo(2500));
		Thread.sleep(1000);     // 늦게 도착한 중복이 더해지지 않는지 조금 더 지켜보기
		assertThat(consumer.total(301)).isEqualTo(2500);
	}

	@Test
	@DisplayName("4번: 금액이 0 이하면 DLT 로 가고 합계엔 안 들어감")
	void deadLetter() throws Exception {
		String bad = id();
		sendDirect(new HwOrder(bad, 401, -100));
		sendDirect(new HwOrder(id(), 401, 800));

		await().atMost(Duration.ofSeconds(10)).untilAsserted(() -> {
			assertThat(dltConsumer.rejected()).contains(bad);
			assertThat(consumer.total(401)).isEqualTo(800);
		});
	}
}
