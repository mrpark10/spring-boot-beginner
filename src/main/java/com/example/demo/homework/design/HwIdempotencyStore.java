package com.example.demo.homework.design;

import java.util.function.Supplier;

/*
 * 시스템 설계와 면접 과제 4번 (10장 결제) — 멱등 키 (Idempotency-Key)
 *
 *  손님 앱이 결제 요청에 Idempotency-Key 헤더를 붙여요. 네트워크가 끊겨 같은 요청을 다시 보내도
 *  결제는 딱 한 번만 일어나고, 두 번째부터는 첫 번째 결과를 그대로 돌려줘야 해요.
 *
 *  - process(key, action): 처음 보는 key 면 action 을 실행해서 결과를 저장하고 돌려주기
 *                           본 적 있는 key 면 action 을 실행하지 말고 저장된 결과 돌려주기
 *  - ⚠️ 여러 스레드가 같은 key 로 동시에 불러도 action 은 딱 한 번! (채점기가 스레드 20개로 확인)
 *  - action 이 예외를 던지면 저장하지 않고 그대로 던지기 (다음 재시도 때 다시 실행될 수 있게)
 *  (힌트: ConcurrentHashMap.computeIfAbsent)
 */
public class HwIdempotencyStore {

	public String process(String key, Supplier<String> action) {
		throw new UnsupportedOperationException("TODO 4번");
	}
}
