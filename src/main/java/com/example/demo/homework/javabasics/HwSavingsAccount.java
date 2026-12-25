package com.example.demo.homework.javabasics;

/*
 * 3번 (11장 상속) 적금 계좌 — HwBankAccount 를 물려받아요
 *      - 생성자 HwSavingsAccount(String owner, double rate)  (rate 0.03 = 3%)
 *      - addInterest(): 지금 잔액 × rate 만큼 입금 (소수점 아래는 버려요: (long) 로 바꾸기)
 *      - withdraw 를 **재정의(@Override)** 해서, 적금은 한 번에 100,000 원보다 많이 못 빼요 → false
 *        그 밖에는 부모의 withdraw 규칙 그대로 (💡 super.withdraw(amount))
 *      ⚠️ 잔액은 부모의 private 필드라 여기서 직접 못 건드려요. getBalance() · deposit() 을 쓰세요
 */
public class HwSavingsAccount extends HwBankAccount {

	public HwSavingsAccount(String owner, double rate) {
		super(owner);
		// TODO 3번
	}

	public void addInterest() {
		throw new UnsupportedOperationException("TODO 3번");
	}

	// TODO 3번: withdraw 재정의
}
