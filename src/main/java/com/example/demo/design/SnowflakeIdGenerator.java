package com.example.demo.design;

import java.util.function.LongSupplier;

/**
 * ===== 시스템 설계 4장: 서버 여러 대가 겹치지 않는 id 만들기 (Snowflake) =====
 *
 *  64비트 = [0 | 시간 41비트 (ms, 약 69년) | 서버 번호 10비트 (1024대) | 순번 12비트 (ms 당 4096개)]
 *  - DB AUTO_INCREMENT 없이 각 서버가 혼자 만들어도 안 겹쳐요
 *  - 앞이 시간이라 대략 시간 순으로 정렬돼요
 *  - 시계는 바꿔 끼울 수 있게 (테스트에서 시간 고정)
 */
public class SnowflakeIdGenerator {

	static final long EPOCH = 1767225600000L;          // 2026-01-01T00:00:00Z — 이 시각부터 센 ms
	static final int MACHINE_BITS = 10;
	static final int SEQUENCE_BITS = 12;
	static final long MAX_SEQUENCE = (1L << SEQUENCE_BITS) - 1;   // 4095

	private final long machineId;
	private final LongSupplier clock;
	private long lastMillis = -1;
	private long sequence = 0;

	public SnowflakeIdGenerator(long machineId) {
		this(machineId, System::currentTimeMillis);
	}

	public SnowflakeIdGenerator(long machineId, LongSupplier clock) {
		if (machineId < 0 || machineId >= (1L << MACHINE_BITS)) {
			throw new IllegalArgumentException("서버 번호는 0~1023: " + machineId);
		}
		this.machineId = machineId;
		this.clock = clock;
	}

	public synchronized long nextId() {
		long now = clock.getAsLong();
		if (now < lastMillis) {
			throw new IllegalStateException("시계가 거꾸로 갔어요 (" + (lastMillis - now) + "ms) — id 가 겹칠 수 있어서 멈춰요");
		}
		if (now == lastMillis) {
			sequence = (sequence + 1) & MAX_SEQUENCE;
			if (sequence == 0) {                         // 이 ms 의 4096개를 다 씀 → 다음 ms 까지 기다리기
				while (now <= lastMillis) {
					now = clock.getAsLong();
				}
			}
		} else {
			sequence = 0;
		}
		lastMillis = now;
		return ((now - EPOCH) << (MACHINE_BITS + SEQUENCE_BITS)) | (machineId << SEQUENCE_BITS) | sequence;
	}

	/** id 를 다시 쪼개 보기 (설명용) */
	public static String explain(long id) {
		long millis = (id >> (MACHINE_BITS + SEQUENCE_BITS)) + EPOCH;
		long machine = (id >> SEQUENCE_BITS) & ((1L << MACHINE_BITS) - 1);
		long seq = id & MAX_SEQUENCE;
		return "time=" + java.time.Instant.ofEpochMilli(millis) + " machine=" + machine + " seq=" + seq;
	}
}
