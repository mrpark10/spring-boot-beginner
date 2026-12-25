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

	/** 이 사건의 DLT 메시지 (아직 없으면 null) — 다른 테스트의 DLT 메시지와 헷갈리지 않게 eventId 로 찾아요 */
	private DeadLetterConsumer.DeadLetter deadLetterOf(LoanEvent event) {
		return deadLetters.deadLetters().stream()
			.filter(d -> d.event().eventId().equals(event.eventId()))
			.findFirst()
			.orElse(null);
	}

	@Test
	void 그룹이_다르면_같은_메시지를_각자_받는다() throws Exception {
		producer.send(LoanEvent.of(LoanEvent.Type.BORROWED, 1, 3)).get();
		producer.send(LoanEvent.of(LoanEvent.Type.BORROWED, 2, 3)).get();

		waitUpTo10s().untilAsserted(() -> {
			assertThat(notification.sent()).contains("1번 회원님, 3번 책 대출 완료", "2번 회원님, 3번 책 대출 완료");
			assertThat(stats.borrowsPerBook()).containsEntry(3L, 2);
		});
	}

	@Test
	void 같은_키는_같은_파티션() throws Exception {
		LoanEvent borrowed = LoanEvent.of(LoanEvent.Type.BORROWED, 7, 9);
		LoanEvent returned = LoanEvent.of(LoanEvent.Type.RETURNED, 7, 9);
		int first = producer.send(borrowed).get().getRecordMetadata().partition();
		int second = producer.send(returned).get().getRecordMetadata().partition();
		assertThat(second).isEqualTo(first);
		// 다 받을 때까지 기다렸다 끝내요 — 안 그러면 이 메시지가 다음 테스트 중에 도착해서 그 테스트의 숫자를 바꿔요
		waitUpTo10s().until(() -> notification.attemptsFor(borrowed.eventId()) == 1 && notification.attemptsFor(returned.eventId()) == 1);
	}

	@Test
	void 계속_실패하면_재시도_후_DLT() throws Exception {
		LoanEvent event = LoanEvent.of(LoanEvent.Type.BORROWED, NotificationConsumer.BROKEN_MEMBER, 2);
		producer.send(event).get();

		DeadLetterConsumer.DeadLetter dead = waitUpTo10s().until(() -> deadLetterOf(event), java.util.Objects::nonNull);
		assertThat(notification.attemptsFor(event.eventId())).as("처음 1번 + 재시도 2번").isEqualTo(3);
		assertThat(dead.reason()).contains("메일 서버가");
	}

	@Test
	void 잘못된_데이터는_재시도_없이_DLT() throws Exception {
		LoanEvent event = LoanEvent.of(LoanEvent.Type.BORROWED, 2, 0);
		producer.send(event).get();

		waitUpTo10s().until(() -> deadLetterOf(event), java.util.Objects::nonNull);
		assertThat(notification.attemptsFor(event.eventId())).isEqualTo(1);
	}

	@Test
	void 같은_사건이_두_번_와도_알림은_한_번() throws Exception {
		LoanEvent event = LoanEvent.of(LoanEvent.Type.BORROWED, 4, 1);
		producer.send(event).get();
		producer.send(event).get();

		waitUpTo10s().until(() -> notification.attemptsFor(event.eventId()) == 2);
		assertThat(notification.sent()).containsOnlyOnce("4번 회원님, 1번 책 대출 완료");
		assertThat(stats.borrowsPerBook()).as("통계는 멱등하지 않아서 두 번 셈 (7장)").containsEntry(1L, 2);
	}

	@Test
	void outbox_로_저장한_사건은_relay_가_보낸다() {
		outboxService.borrow(new LoanRequest(2L, 5L));
		waitUpTo10s().untilAsserted(() -> {
			assertThat(outboxService.unsentCount()).isZero();
			assertThat(notification.sent()).contains("2번 회원님, 5번 책 대출 완료");
		});
	}
}
