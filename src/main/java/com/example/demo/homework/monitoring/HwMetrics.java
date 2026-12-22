package com.example.demo.homework.monitoring;

import java.util.concurrent.atomic.AtomicInteger;

import io.micrometer.core.instrument.MeterRegistry;

/*
 * 모니터링과 로그 과제 2~4번 (6장) — 채점기가 new HwMetrics(new SimpleMeterRegistry()) 로 만들어요
 *
 * 2번 search(category): Counter "hw.search" 에 태그 category 를 달아 1 올리기
 *      - category 는 "novel", "it", "kids" 만 그대로. 그 밖의 값(null 포함)은 전부 "other"  ← 카디널리티 지키기!
 *        (⚠️ Set.of(...).contains(null) 은 false 가 아니라 NullPointerException 이에요)
 * 3번 checkout(work): Timer "hw.checkout" 으로 work 실행 시간을 기록 (work 는 꼭 실행돼야 해요)
 * 4번 Gauge "hw.active.users" — 지금 로그인한 사람 수 (activeUsers 값)
 *      - 생성자에서 등록하세요 (힌트: Gauge.builder(이름, activeUsers, AtomicInteger::get).register(registry))
 *      - login() 은 +1, logout() 은 -1 (0 아래로는 안 내려가게)
 */
public class HwMetrics {

	private final MeterRegistry registry;
	private final AtomicInteger activeUsers = new AtomicInteger();

	public HwMetrics(MeterRegistry registry) {
		this.registry = registry;
		// TODO 4번: Gauge 등록
	}

	public void search(String category) {
		// TODO 2번
	}

	public void checkout(Runnable work) {
		// TODO 3번
		work.run();
	}

	public void login() {
		// TODO 4번
	}

	public void logout() {
		// TODO 4번
	}
}
