package com.example.demo.homework.javabasics;

/*
 * ===== 자바 기초 과제 2 — 클래스 · 캡슐화 · static · 상속 · 인터페이스 =====  (자바기초 08 ~ 12장)
 *
 * ▶ 채점: ./gradlew homework -Phw=java
 * ▶ 이 과제는 파일 5개예요: HwBankAccount(1·2번), HwSavingsAccount(3번), HwShape · HwCircle · HwRectangle(4번)
 *
 * 1번 (08·09장 캡슐화) 은행 계좌
 *      - 잔액(balance)은 private. 바깥에선 getBalance() 로만 읽어요
 *      - 생성자 HwBankAccount(String owner) — 잔액 0 으로 시작
 *      - deposit(amount): 0 이하면 IllegalArgumentException, 아니면 잔액 +
 *      - withdraw(amount): 0 이하면 IllegalArgumentException. 잔액이 모자라면 false (잔액 그대로), 아니면 빼고 true
 * 2번 (10장 static · final) 계좌 번호
 *      - 계좌를 만들 때마다 번호가 1, 2, 3 ... 으로 붙어요. getNumber() 는 "ACC-1" 같은 글자
 *      - 번호는 한 번 정하면 못 바꾸게 final
 *      - static createdCount() — 지금까지 만든 계좌 수
 *      💡 static 변수 하나를 모든 계좌가 같이 써요
 */
public class HwBankAccount {

	// TODO 1번, 2번: 필드

	public HwBankAccount(String owner) {
		// TODO 1번, 2번
	}

	public String getOwner() {
		throw new UnsupportedOperationException("TODO 1번");
	}

	public long getBalance() {
		throw new UnsupportedOperationException("TODO 1번");
	}

	public void deposit(long amount) {
		throw new UnsupportedOperationException("TODO 1번");
	}

	public boolean withdraw(long amount) {
		throw new UnsupportedOperationException("TODO 1번");
	}

	public String getNumber() {
		throw new UnsupportedOperationException("TODO 2번");
	}

	public static int createdCount() {
		throw new UnsupportedOperationException("TODO 2번");
	}
}
