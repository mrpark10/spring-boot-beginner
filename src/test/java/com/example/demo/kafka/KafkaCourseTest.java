package com.example.demo.kafka;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.kafka.KafkaContainer;

import com.example.demo.lesson9.LoanRequest;

/**
 * 메시지 큐와 Kafka 과정 — 진짜 Kafka(Testcontainers)로 확인
 * 메시지는 비동기라서 "기다렸다가 확인" 해요 (Awaitility — Thread.sleep 대신)
 */
@Testcontainers(disabledWithoutDocker = true)
// 다른 테스트와 같은 메모리 DB(jdbc:h2:mem:demo)를 나눠 쓰지 않게 — 여기서 빌린 책이 다른 테스트의 재고를 바꾸지 않도록
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:kafka-test;MODE=MySQL;DATABASE_TO_LOWER=TRUE")
@ActiveProfiles("kafka")
class KafkaCourseTest {

	@Container
	@ServiceConnection
	static KafkaContainer kafka = new KafkaContainer("apache/kafka:4.1.0");

	@Autowired
	LoanEventProducer producer;
	@Autowired
	NotificationConsumer notification;
	@Autowired
	StatsConsumer stats;
	@Autowired
	DeadLetterConsumer deadLetters;
	@Autowired
	OutboxService outboxService;

	@BeforeEach
	void reset() {
		notification.reset();
		stats.reset();
		deadLetters.reset();
	}

	private static org.awaitility.core.ConditionFactory waitUpTo10s() {
		return await().atMost(Duration.ofSeconds(10));
	}

	@Test
	void 그룹이_다르면_같은_메시지를_각자_받는다() throws Exception {
		producer.send(LoanEvent.of(LoanEvent.Type.BORROWED, 1, 3)).get();
		producer.send(LoanEvent.of(LoanEvent.Type.BORROWED, 2, 3)).get();

		waitUpTo10s().untilAsserted(() -> {
			assertThat(notification.sent()).hasSize(2);
			assertThat(stats.borrowsPerBook()).containsEntry(3L, 2);
		});
	}

	@Test
	void 같은_키는_같은_파티션() throws Exception {
		int first = producer.send(LoanEvent.of(LoanEvent.Type.BORROWED, 7, 1)).get().getRecordMetadata().partition();
		int second = producer.send(LoanEvent.of(LoanEvent.Type.RETURNED, 7, 1)).get().getRecordMetadata().partition();
		assertThat(second).isEqualTo(first);
	}

	@Test
	void 계속_실패하면_재시도_후_DLT() throws Exception {
		producer.send(LoanEvent.of(LoanEvent.Type.BORROWED, NotificationConsumer.BROKEN_MEMBER, 2)).get();

		waitUpTo10s().untilAsserted(() -> assertThat(deadLetters.deadLetters()).hasSize(1));
		assertThat(notification.attempts()).as("처음 1번 + 재시도 2번").isEqualTo(3);
		assertThat(deadLetters.deadLetters().get(0).reason()).contains("메일 서버가");
	}

	@Test
	void 잘못된_데이터는_재시도_없이_DLT() throws Exception {
		producer.send(LoanEvent.of(LoanEvent.Type.BORROWED, 2, 0)).get();

		waitUpTo10s().untilAsserted(() -> assertThat(deadLetters.deadLetters()).hasSize(1));
		assertThat(notification.attempts()).isEqualTo(1);
	}

	@Test
	void 같은_사건이_두_번_와도_알림은_한_번() throws Exception {
		LoanEvent event = LoanEvent.of(LoanEvent.Type.BORROWED, 4, 1);
		producer.send(event).get();
		producer.send(event).get();

		waitUpTo10s().untilAsserted(() -> assertThat(notification.attempts()).isEqualTo(2));
		assertThat(notification.sent()).hasSize(1);
		assertThat(stats.borrowsPerBook()).as("통계는 멱등하지 않아서 두 번 셈 (7장)").containsEntry(1L, 2);
	}

	@Test
	void outbox_로_저장한_사건은_relay_가_보낸다() {
		outboxService.borrow(new LoanRequest(2L, 5L));
		waitUpTo10s().untilAsserted(() -> {
			assertThat(outboxService.unsentCount()).isZero();
			assertThat(notification.sent()).containsExactly("2번 회원님, 5번 책 대출 완료");
		});
	}
}
