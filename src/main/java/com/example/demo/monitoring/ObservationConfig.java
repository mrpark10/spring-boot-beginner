package com.example.demo.monitoring;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.observation.ServerRequestObservationContext;

import io.micrometer.observation.ObservationPredicate;

/**
 * ===== 모니터링과 로그 10장: 추적할 필요 없는 요청은 빼기 =====
 * Prometheus 가 5초마다 /actuator/prometheus 를 부르는데, 이것까지 추적하면 Jaeger 가 쓸모없는 기록으로 가득 차요.
 * (주의: 같이 http.server.requests 지표에서도 빠져요 — 대시보드도 /actuator 는 원래 빼고 봐요)
 */
@Configuration
public class ObservationConfig {

	@Bean
	ObservationPredicate skipActuatorObservations() {
		return (name, context) -> !(context instanceof ServerRequestObservationContext server
				&& server.getCarrier().getRequestURI().startsWith("/actuator"));
	}
}
