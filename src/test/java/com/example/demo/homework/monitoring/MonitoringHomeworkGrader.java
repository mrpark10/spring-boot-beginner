package com.example.demo.homework.monitoring;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.yaml.snakeyaml.Yaml;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import jakarta.servlet.ServletException;

@Tag("homework")
@DisplayName("모니터링과 로그 과제")
class MonitoringHomeworkGrader {

	private String clientIdSeen(String header) throws Exception {
		AtomicReference<String> seen = new AtomicReference<>();
		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/x");
		if (header != null) {
			request.addHeader("X-Client-Id", header);
		}
		new HwClientIdFilter().doFilter(request, new MockHttpServletResponse(),
				(req, res) -> seen.set(MDC.get(HwClientIdFilter.MDC_KEY)));
		return seen.get();
	}

	@Test
	@DisplayName("1번: MDC 에 clientId — 넣고, 기본값, 끝나면 지우기 (예외가 나도)")
	void mdc() throws Exception {
		assertThat(clientIdSeen("mobile-app")).isEqualTo("mobile-app");
		assertThat(clientIdSeen(null)).isEqualTo("anonymous");
		assertThat(clientIdSeen("  ")).isEqualTo("anonymous");
		assertThat(MDC.get(HwClientIdFilter.MDC_KEY)).as("요청이 끝나면 지워야 해요").isNull();

		MockHttpServletRequest request = new MockHttpServletRequest("GET", "/x");
		request.addHeader("X-Client-Id", "boom");
		assertThatThrownBy(() -> new HwClientIdFilter().doFilter(request, new MockHttpServletResponse(),
				(req, res) -> { throw new ServletException("터짐"); })).isInstanceOf(ServletException.class);
		assertThat(MDC.get(HwClientIdFilter.MDC_KEY)).as("예외가 나도 지워야 해요 (finally)").isNull();
	}

	@Test
	@DisplayName("2번: Counter hw.search — 정해진 카테고리만, 나머지는 other")
	void counter() {
		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		HwMetrics metrics = new HwMetrics(registry);
		metrics.search("novel");
		metrics.search("novel");
		metrics.search("it");
		metrics.search("user-1234");
		metrics.search(null);

		assertThat(registry.counter("hw.search", "category", "novel").count()).isEqualTo(2);
		assertThat(registry.counter("hw.search", "category", "it").count()).isEqualTo(1);
		assertThat(registry.counter("hw.search", "category", "other").count()).isEqualTo(2);
		assertThat(registry.find("hw.search").counters()).as("태그 값 종류는 3개뿐 (novel, it, other)").hasSize(3);
	}

	@Test
	@DisplayName("3번: Timer hw.checkout — 실행하고 시간 기록")
	void timer() {
		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		HwMetrics metrics = new HwMetrics(registry);
		int[] ran = {0};
		metrics.checkout(() -> {
			ran[0]++;
			try {
				Thread.sleep(30);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
			}
		});
		Timer timer = registry.find("hw.checkout").timer();
		assertThat(ran[0]).as("work 는 딱 한 번 실행").isEqualTo(1);
		assertThat(timer).as("hw.checkout Timer 가 없어요").isNotNull();
		assertThat(timer.count()).isEqualTo(1);
		assertThat(timer.totalTime(TimeUnit.MILLISECONDS)).isGreaterThanOrEqualTo(25);
	}

	@Test
	@DisplayName("4번: Gauge hw.active.users — 오르내림, 0 아래로 안 감")
	void gauge() {
		SimpleMeterRegistry registry = new SimpleMeterRegistry();
		HwMetrics metrics = new HwMetrics(registry);
		Gauge gauge = registry.find("hw.active.users").gauge();
		assertThat(gauge).as("생성자에서 Gauge 를 등록하세요").isNotNull();
		metrics.login();
		metrics.login();
		metrics.login();
		metrics.logout();
		assertThat(gauge.value()).isEqualTo(2);
		metrics.logout();
		metrics.logout();
		metrics.logout();
		assertThat(gauge.value()).isZero();
	}

	@Test
	@DisplayName("5번: 개인정보 마스킹")
	void masking() {
		assertThat(HwLogMasker.maskPhone("010-1234-5678")).isEqualTo("010-****-5678");
		assertThat(HwLogMasker.maskPhone("010-123-5678")).isEqualTo("010-***-5678");
		assertThat(HwLogMasker.maskPhone("01012345678")).isEqualTo("010****5678");
		assertThat(HwLogMasker.maskEmail("chulsoo@example.com")).isEqualTo("ch*****@example.com");
		assertThat(HwLogMasker.maskEmail("ab@b.com")).isEqualTo("ab@b.com");
		assertThat(HwLogMasker.maskEmail("a@b.com")).isEqualTo("a@b.com");
		assertThat(HwLogMasker.maskPhone(null)).isNull();
		assertThat(HwLogMasker.maskEmail(null)).isNull();
	}

	@Test
	@DisplayName("6번: 알림 규칙 TooManyNoStock (monitoring/homework/hw-alert-rules.yml)")
	@SuppressWarnings("unchecked")
	void alertRule() throws Exception {
		Map<String, Object> root = new Yaml().load(Files.readString(Path.of("monitoring/homework/hw-alert-rules.yml")));
		List<Map<String, Object>> groups = (List<Map<String, Object>>) root.get("groups");
		Map<String, Object> rule = groups.stream()
				.flatMap(g -> ((List<Map<String, Object>>) g.get("rules")).stream())
				.filter(r -> "TooManyNoStock".equals(r.get("alert")))
				.findFirst().orElse(null);
		assertThat(rule).as("alert: TooManyNoStock 규칙이 없어요").isNotNull();

		String expr = String.valueOf(rule.get("expr")).replace(" ", "");
		assertThat(expr).as("expr").contains("rate(").contains("library_loans_total").contains("result=\"no_stock\"")
				.contains("[5m]").contains(">0.5");
		assertThat(String.valueOf(rule.get("for"))).as("for").isEqualTo("2m");
		assertThat((Map<String, Object>) rule.get("labels")).as("labels").containsEntry("severity", "warning");
		assertThat((Map<String, Object>) rule.get("annotations")).as("annotations").containsKey("summary");
	}
}
