package com.example.demo.homework.javabasics;

import java.util.List;
import java.util.Map;

/*
 * ===== 자바 기초 과제 3 — String · 예외 · 컬렉션 · 제네릭 =====  (자바기초 13 ~ 16장)
 *
 * ▶ 채점: ./gradlew homework -Phw=java
 * ▶ 17·18장 문제는 HwStudent.java · HwGrade.java · HwBook.java 에 있어요
 *
 * 1번 (13장 String) isPalindrome(text) — 공백을 빼고 대소문자 무시하고, 앞뒤가 같은가요?
 *      "Never odd or even" → true,  "기러기" → true,  "Hello" → false
 * 2번 (13장) initials(fullName) — 단어마다 첫 글자를 대문자로 이어 붙이기.  " kim  min  jun " → "KMJ"
 *      💡 trim(), split("\\s+"), charAt(0), Character.toUpperCase / StringBuilder
 * 3번 (14장 예외) parseAge(text) — 글자를 나이(int)로
 *      - 숫자가 아니면 IllegalArgumentException("숫자가 아니에요: " + text) — 원래 예외(NumberFormatException)를 cause 로 넘기기
 *      - 0 ~ 150 밖이면 IllegalArgumentException("나이 범위: " + age)
 * 4번 (15장 컬렉션) wordCount(text) — 단어(공백으로 나눔, 소문자로)별 개수. 단어 **가나다(알파벳)순** 으로 정렬된 Map
 *      wordCount("b a B") → {a=1, b=2}      💡 TreeMap, getOrDefault 또는 merge
 * 5번 (15장) uniqueSorted(numbers) — 중복을 없애고 작은 순서대로. 원본 리스트는 그대로   💡 new TreeSet<>(numbers)
 * 6번 (16장 제네릭) maxOf(items) — 가장 큰 값. 비교할 수 있는(Comparable) 무엇이든! 빈 리스트면 IllegalArgumentException
 *      maxOf(List.of(3, 9, 2)) → 9,  maxOf(List.of("사과", "바나나")) → "사과"
 */
public class JavaHw3Core {

	public static boolean isPalindrome(String text) {
		throw new UnsupportedOperationException("TODO 1번");
	}

	public static String initials(String fullName) {
		throw new UnsupportedOperationException("TODO 2번");
	}

	public static int parseAge(String text) {
		throw new UnsupportedOperationException("TODO 3번");
	}

	public static Map<String, Integer> wordCount(String text) {
		throw new UnsupportedOperationException("TODO 4번");
	}

	public static List<Integer> uniqueSorted(List<Integer> numbers) {
		throw new UnsupportedOperationException("TODO 5번");
	}

	public static <T extends Comparable<T>> T maxOf(List<T> items) {
		throw new UnsupportedOperationException("TODO 6번");
	}
}
