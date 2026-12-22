package com.example.demo.monitoring;

import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.stereotype.Component;

/**
 * ===== 모니터링과 로그 5장: 우리 앱만의 건강 검사 =====
 * /actuator/health 의 components 에 "notificationQueue" 로 나와요.
 * 알림이 1000개 넘게 쌓이면 DOWN → 로드밸런서·쿠버네티스가 알아채요.
 */
@Component
public class NotificationQueueHealthIndicator implements HealthIndicator {

	static final int LIMIT = 1000;

	private final LibraryMetrics metrics;

	public NotificationQueueHealthIndicator(LibraryMetrics metrics) {
		this.metrics = metrics;
	}

	@Override
	public Health health() {
		int size = metrics.queueSize();
		Health.Builder builder = size > LIMIT ? Health.down() : Health.up();
		return builder.withDetail("size", size).withDetail("limit", LIMIT).build();
	}
}
