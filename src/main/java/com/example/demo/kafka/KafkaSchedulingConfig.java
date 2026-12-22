package com.example.demo.kafka;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableScheduling;

/** 8장: outbox relay 의 @Scheduled 를 켜요 (kafka 프로필에서만) */
@Configuration
@Profile("kafka")
@EnableScheduling
public class KafkaSchedulingConfig {
}
