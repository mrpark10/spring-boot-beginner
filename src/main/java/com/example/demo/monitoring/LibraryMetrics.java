package com.example.demo.monitoring;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Supplier;

import org.springframework.stereotype.Component;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;

/**
 * ===== 모니터링과 로그 6장: 우리 앱만의 지표 만들기 (Micrometer) =====
 *
 *  Counter  — 계속 올라가기만 하는 수     (대출 몇 번? 실패 몇 번?)
 *  Timer    — 걸린 시간 + 횟수            (작업이 얼마나 걸려?)
 *  Gauge    — 지금 이 순간의 값 (오르내림) (대기열에 몇 개?)
 *
 * MeterRegistry 에 등록하면 /actuator/metrics, /actuator/prometheus 에 자동으로 나와요.
 */
@Component
public class LibraryMetrics {

	private final MeterRegistry registry;
	private final ConcurrentLinkedQueue<String> notificationQueue = new ConcurrentLinkedQueue<>();
	private final Timer workTimer;

	public LibraryMetrics(MeterRegistry registry) {
		this.registry = registry;
		this.workTimer = Timer.builder("library.work")
				.description("느린 작업 흉내에 걸린 시간")
				.publishPercentileHistogram()                 // Prometheus 에서 p95, p99 계산용 (7장)
				.register(registry);
		Gauge.builder("library.notification.queue.size", notificationQueue, ConcurrentLinkedQueue::size)
				.description("보내지 못하고 쌓인 알림 수")
				.register(registry);
	}

	/** 대출 결과 세기 — 태그(result)로 성공·실패를 나눠요. 태그 값은 몇 가지로 정해진 것만! (6장 카디널리티) */
	public void loan(String result) {
		Counter.builder("library.loans")
				.description("대출 시도 수")
				.tag("result", result)
				.register(registry)                           // 같은 이름+태그면 이미 있는 걸 돌려줘요
				.increment();
	}

	public <T> T timeWork(Supplier<T> work) {
		return workTimer.record(work);
	}

	public int enqueue(int n) {
		for (int i = 0; i < n; i++) {
			notificationQueue.add("알림" + i);
		}
		return notificationQueue.size();
	}

	public int drain() {
		int size = notificationQueue.size();
		notificationQueue.clear();
		return size;
	}

	public int queueSize() {
		return notificationQueue.size();
	}
}
