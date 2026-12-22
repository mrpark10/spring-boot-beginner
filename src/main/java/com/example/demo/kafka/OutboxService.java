package com.example.demo.kafka;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.lesson9.LibraryService;
import com.example.demo.lesson9.LoanRequest;
import com.example.demo.lesson9.LoanResponse;

import tools.jackson.databind.ObjectMapper;

/**
 * ===== 메시지 큐와 Kafka 8장: Transactional Outbox =====
 *
 * 문제: "DB 에 대출 저장" 과 "Kafka 에 보내기" 는 하나의 트랜잭션이 아니에요.
 *       저장은 됐는데 보내기 직전에 서버가 죽으면? → 대출은 있는데 알림·통계는 영원히 모름
 * 해결: 같은 DB 트랜잭션 안에서 outbox 테이블에 "보낼 메시지" 를 같이 저장 (둘 다 되거나 둘 다 안 되거나)
 *       → 따로 도는 relay 가 outbox 를 읽어 Kafka 로 보내고 sent_at 표시
 * 대가: 최소 한 번(at-least-once) — 보내고 표시하기 전에 죽으면 다시 보내요 → 받는 쪽 멱등성(7장) 필수
 */
@Service
@Profile("kafka")
public class OutboxService {

	private static final Logger log = LoggerFactory.getLogger(OutboxService.class);

	private final LibraryService libraryService;
	private final JdbcTemplate jdbcTemplate;
	private final ObjectMapper objectMapper;
	private final KafkaTemplate<String, LoanEvent> kafkaTemplate;

	public OutboxService(LibraryService libraryService, JdbcTemplate jdbcTemplate, ObjectMapper objectMapper,
			KafkaTemplate<String, LoanEvent> kafkaTemplate) {
		this.libraryService = libraryService;
		this.jdbcTemplate = jdbcTemplate;
		this.objectMapper = objectMapper;
		this.kafkaTemplate = kafkaTemplate;
	}

	/** 대출 + outbox 저장을 한 트랜잭션으로 */
	@Transactional
	public LoanResponse borrow(LoanRequest request) {
		LoanResponse response = libraryService.borrow(request);         // 9강 대출 (같은 트랜잭션에 참여)
		LoanEvent event = LoanEvent.of(LoanEvent.Type.BORROWED, request.memberId(), request.bookId());
		jdbcTemplate.update("INSERT INTO outbox_events (event_id, topic, message_key, payload) VALUES (?, ?, ?, ?)",
				event.eventId(), KafkaTopics.LOAN_EVENTS, String.valueOf(event.memberId()),
				objectMapper.writeValueAsString(event));
		return response;
	}

	/** relay: 1초마다 아직 안 보낸 것을 보내기 */
	@Scheduled(fixedDelay = 1000)
	public void relay() {
		List<Map<String, Object>> rows = jdbcTemplate.queryForList(
				"SELECT id, topic, message_key, payload FROM outbox_events WHERE sent_at IS NULL ORDER BY id LIMIT 100");
		for (Map<String, Object> row : rows) {
			try {
				LoanEvent event = objectMapper.readValue((String) row.get("payload"), LoanEvent.class);
				kafkaTemplate.send((String) row.get("topic"), (String) row.get("message_key"), event)
						.get();                                                   // 정말 보내졌는지 기다리기
				jdbcTemplate.update("UPDATE outbox_events SET sent_at = CURRENT_TIMESTAMP WHERE id = ?", row.get("id"));
				log.info("outbox 보냄 id={}", row.get("id"));
			} catch (Exception e) {
				log.warn("outbox 보내기 실패, 다음에 다시 id={}", row.get("id"), e);
				return;                                                           // 순서를 지키려고 여기서 멈춤
			}
		}
	}

	public long unsentCount() {
		Long count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM outbox_events WHERE sent_at IS NULL", Long.class);
		return count == null ? 0 : count;
	}
}
