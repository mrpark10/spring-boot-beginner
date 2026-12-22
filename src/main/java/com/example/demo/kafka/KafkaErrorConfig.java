package com.example.demo.kafka;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * ===== 메시지 큐와 Kafka 6장: 실패하면 다시, 그래도 안 되면 DLT 로 =====
 *
 * 리스너가 예외를 던지면: 0.5초 쉬고 다시 → 또 실패 → 0.5초 쉬고 다시 → 그래도 실패면
 * "<원래 토픽>-dlt" (Dead Letter Topic, 처리 못 한 메시지 보관함) 로 보내고 다음 메시지로 넘어가요.
 * 이게 없으면 실패한 메시지 하나 때문에 그 파티션이 영원히 멈춰요 (poison pill).
 *
 * 이 Bean 하나로 스프링 부트가 만드는 모든 리스너에 적용돼요.
 */
@Configuration
@Profile("kafka")
public class KafkaErrorConfig {

	@Bean
	DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<Object, Object> template) {
		DeadLetterPublishingRecoverer recoverer = new DeadLetterPublishingRecoverer(template);
		DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, new FixedBackOff(500L, 2));  // 처음 1번 + 다시 2번
		handler.addNotRetryableExceptions(IllegalArgumentException.class);   // 잘못된 데이터는 몇 번 해도 실패 → 바로 DLT
		return handler;
	}
}
