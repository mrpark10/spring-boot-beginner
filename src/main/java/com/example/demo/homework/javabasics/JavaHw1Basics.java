package com.example.demo.homework.javabasics;

/*
 * ===== 자바 기초 과제 1 — 변수 · 조건 · 반복 · 배열 · 메서드 =====  (자바기초 02 ~ 07장)
 *
 * ▶ 채점: ./gradlew homework -Phw=java
 * ▶ 직접 실행: 맨 아래 main 의 ▶ 버튼 (IntelliJ)
 *
 * 1번 (04장 조건문) grade(score) — 90 이상 "A", 80 이상 "B", 70 이상 "C", 나머지 "F"
 *      0 ~ 100 밖이면 throw new IllegalArgumentException("점수는 0~100")
 * 2번 (05장 반복문) sumOfMultiples(n) — n 보다 작은 수 중 3 또는 5 의 배수를 모두 더하기
 *      sumOfMultiples(10) → 3 + 5 + 6 + 9 = 23
 * 3번 (05장) multiplicationTable(dan) — "2 x 1 = 2" ~ "2 x 9 = 18" 9줄을 String 배열로
 * 4번 (06장 배열) secondLargest(numbers) — 두 번째로 큰 수. 같은 수는 하나로 쳐요
 *      {3, 7, 7, 5} → 5.   서로 다른 수가 2개 미만이면 IllegalArgumentException
 * 5번 (06장) reversed(numbers) — 거꾸로 뒤집은 **새 배열**. 원래 배열은 그대로!
 * 6번 (07장 메서드) isPrime(n) — 소수인가요? (1 과 음수는 소수가 아니에요)
 * 7번 (07장 재귀) gcd(a, b) — 최대공약수. 유클리드 호제법: gcd(a, b) = gcd(b, a % b), b 가 0 이면 a
 *      gcd(12, 18) → 6
 */
public class JavaHw1Basics {

	public static String grade(int score) {
		throw new UnsupportedOperationException("TODO 1번");
	}

	public static int sumOfMultiples(int n) {
		throw new UnsupportedOperationException("TODO 2번");
	}

	public static String[] multiplicationTable(int dan) {
		throw new UnsupportedOperationException("TODO 3번");
	}

	public static int secondLargest(int[] numbers) {
		throw new UnsupportedOperationException("TODO 4번");
	}

	public static int[] reversed(int[] numbers) {
		throw new UnsupportedOperationException("TODO 5번");
	}

	public static boolean isPrime(int n) {
		throw new UnsupportedOperationException("TODO 6번");
	}

	public static int gcd(int a, int b) {
		throw new UnsupportedOperationException("TODO 7번");
	}

	public static void main(String[] args) {
		System.out.println(grade(95));
		System.out.println(sumOfMultiples(10));
	}
}
