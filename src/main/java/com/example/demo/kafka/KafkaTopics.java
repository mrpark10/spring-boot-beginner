package com.example.demo.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.config.TopicBuilder;

/** 3장: 토픽을 코드로 — 서버가 켜질 때 없으면 만들어요 (KafkaAdmin) */
@Configuration
@Profile("kafka")
public class KafkaTopics {

	public static final String LOAN_EVENTS = "library.loan-events";
	public static final String LOAN_EVENTS_DLT = LOAN_EVENTS + "-dlt";

	@Bean
	NewTopic loanEvents() {
		return TopicBuilder.name(LOAN_EVENTS).partitions(3).replicas(1).build();   // 운영은 replicas(3)
	}

	@Bean
	NewTopic loanEventsDlt() {
		return TopicBuilder.name(LOAN_EVENTS_DLT).partitions(1).replicas(1).build();
	}
}
