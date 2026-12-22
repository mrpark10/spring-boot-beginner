package com.example.demo.monitoring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import io.micrometer.core.instrument.MeterRegistry;

/** 모니터링과 로그 과정 — 요청 번호, 지표, 헬스 체크가 정말 동작하나 */
@SpringBootTest
@AutoConfigureMockMvc
class MonitoringCourseTest {

	@Autowired
	MockMvc mockMvc;
	@Autowired
	MeterRegistry registry;
	@Autowired
	LibraryMetrics metrics;

	@AfterEach
	void clearQueue() {
		metrics.drain();
	}

	@Test
	void 요청_번호를_받으면_그대로_돌려주고_없으면_만든다() throws Exception {
		mockMvc.perform(get("/monitoring/log").header("X-Request-Id", "abc123"))
				.andExpect(header().string("X-Request-Id", "abc123"))
				.andExpect(jsonPath("$.requestId").value("abc123"));

		String generated = mockMvc.perform(get("/monitoring/log"))
				.andReturn().getResponse().getHeader("X-Request-Id");
		assertThat(generated).hasSize(8);
	}

	@Test
	void 대출_카운터가_결과별로_올라간다() throws Exception {
		double before = registry.counter("library.loans", "result", "no_stock").count();
		mockMvc.perform(post("/monitoring/loans").param("result", "no_stock")).andExpect(status().isOk());
		mockMvc.perform(post("/monitoring/loans").param("result", "no_stock")).andExpect(status().isOk());
		assertThat(registry.counter("library.loans", "result", "no_stock").count()).isEqualTo(before + 2);
	}

	@Test
	void 정해지지_않은_태그_값은_거절한다() throws Exception {
		mockMvc.perform(post("/monitoring/loans").param("result", "user-12345")).andExpect(status().isBadRequest());
		assertThat(registry.find("library.loans").tag("result", "user-12345").counter()).isNull();
	}

	@Test
	void 작업_시간이_Timer_에_기록된다() throws Exception {
		long before = registry.timer("library.work").count();
		mockMvc.perform(get("/monitoring/work").param("ms", "10")).andExpect(status().isOk());
		assertThat(registry.timer("library.work").count()).isEqualTo(before + 1);
		assertThat(registry.timer("library.work").max(java.util.concurrent.TimeUnit.MILLISECONDS)).isGreaterThanOrEqualTo(5);
	}

	@Test
	void 대기열이_넘치면_헬스_체크가_DOWN() throws Exception {
		mockMvc.perform(post("/monitoring/queue").param("add", "1500")).andExpect(jsonPath("$.size").value(1500));
		assertThat(registry.get("library.notification.queue.size").gauge().value()).isEqualTo(1500);
		assertThat(new NotificationQueueHealthIndicator(metrics).health().getStatus().getCode()).isEqualTo("DOWN");

		mockMvc.perform(post("/monitoring/queue").param("drain", "true"));
		assertThat(new NotificationQueueHealthIndicator(metrics).health().getStatus().getCode()).isEqualTo("UP");
	}

	@Test
	void 기본_프로필은_health_만_열려_있다() throws Exception {
		mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
		mockMvc.perform(get("/actuator/prometheus")).andExpect(status().isNotFound());
		mockMvc.perform(get("/actuator/env")).andExpect(status().isNotFound());
	}
}
