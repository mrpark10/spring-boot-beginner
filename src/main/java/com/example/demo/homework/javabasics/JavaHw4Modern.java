package com.example.demo.homework.javabasics;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/*
 * ===== 자바 기초 과제 4 — 람다 · 스트림 · Optional · 날짜 · 스레드 =====  (자바기초 19 ~ 24장)
 *
 * ▶ 채점: ./gradlew homework -Phw=java
 * ▶ 1~5번은 for 문 대신 **스트림** 으로 풀어 보세요. 책은 과제 3 의 HwBook 을 써요 (먼저 9번을 푸세요!)
 *
 * 1번 (19장 람다) byPriceThenTitle() — 싼 순서, 가격이 같으면 제목 가나다순으로 정렬하는 Comparator
 *      💡 Comparator.comparingInt(HwBook::price).thenComparing(HwBook::title)
 * 2번 (20장 스트림) titlesCheaperThan(books, price) — price 보다 싼 책 제목을 가나다순 List 로
 * 3번 (20장) averagePriceByCategory(books) — 분야별 평균 가격 Map<String, Double>
 *      💡 Collectors.groupingBy(HwBook::category, Collectors.averagingInt(HwBook::price))
 * 4번 (20장) authorsJoined(books) — 저자를 중복 없이, 가나다순으로, ", " 로 이어 붙인 글자
 * 5번 (21장 Optional) findByTitle(books, title) — 제목이 같은 첫 책을 Optional 로. 없으면 Optional.empty()
 *      priceOf(books, title) — 그 책 가격, 없으면 0   💡 map + orElse (if 문 없이!)
 * 6번 (22장 날짜) dueDate(borrowed) — 빌린 날 + 14일
 *      overdueDays(due, today) — 늦은 날 수. 안 늦었으면 0   💡 ChronoUnit.DAYS.between
 * 7번 (24장 스레드) countWithThreads(threads, perThread) — 스레드 threads 개가 각각 perThread 번 숫자를 1 씩 올리고,
 *      모두 끝난 뒤 최종 숫자를 돌려줘요. 항상 threads × perThread 가 나와야 해요 (경쟁 상태 막기!)
 *      💡 int count++ 는 여러 스레드가 동시에 하면 숫자가 사라져요 → AtomicInteger.incrementAndGet()
 *      💡 thread.join() 으로 다 끝날 때까지 기다리기
 */
public class JavaHw4Modern {

	public static Comparator<HwBook> byPriceThenTitle() {
		throw new UnsupportedOperationException("TODO 1번");
	}

	public static List<String> titlesCheaperThan(List<HwBook> books, int price) {
		throw new UnsupportedOperationException("TODO 2번");
	}

	public static Map<String, Double> averagePriceByCategory(List<HwBook> books) {
		throw new UnsupportedOperationException("TODO 3번");
	}

	public static String authorsJoined(List<HwBook> books) {
		throw new UnsupportedOperationException("TODO 4번");
	}

	public static Optional<HwBook> findByTitle(List<HwBook> books, String title) {
		throw new UnsupportedOperationException("TODO 5번");
	}

	public static int priceOf(List<HwBook> books, String title) {
		throw new UnsupportedOperationException("TODO 5번");
	}

	public static LocalDate dueDate(LocalDate borrowed) {
		throw new UnsupportedOperationException("TODO 6번");
	}

	public static long overdueDays(LocalDate due, LocalDate today) {
		throw new UnsupportedOperationException("TODO 6번");
	}

	public static int countWithThreads(int threads, int perThread) throws InterruptedException {
		throw new UnsupportedOperationException("TODO 7번");
	}
}
