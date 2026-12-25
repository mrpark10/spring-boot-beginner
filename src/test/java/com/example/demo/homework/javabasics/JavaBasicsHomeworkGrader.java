package com.example.demo.homework.javabasics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.lang.reflect.Modifier;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("homework")
@DisplayName("자바 기초 과제")
class JavaBasicsHomeworkGrader {

	@Nested
	@DisplayName("과제 1 (02~07장)")
	class Basics {

		@Test
		@DisplayName("1번: grade")
		void grade() {
			int[] scores = {100, 90, 89, 80, 79, 70, 69, 0};
			String[] expected = {"A", "A", "B", "B", "C", "C", "F", "F"};
			for (int i = 0; i < scores.length; i++) {
				assertThat(JavaHw1Basics.grade(scores[i])).as("grade(" + scores[i] + ")").isEqualTo(expected[i]);
			}
			assertThatThrownBy(() -> JavaHw1Basics.grade(101)).isInstanceOf(IllegalArgumentException.class);
			assertThatThrownBy(() -> JavaHw1Basics.grade(-1)).isInstanceOf(IllegalArgumentException.class);
		}

		@Test
		@DisplayName("2번: sumOfMultiples")
		void sumOfMultiples() {
			assertThat(JavaHw1Basics.sumOfMultiples(10)).isEqualTo(23);
			assertThat(JavaHw1Basics.sumOfMultiples(1000)).isEqualTo(233168);
			assertThat(JavaHw1Basics.sumOfMultiples(3)).isZero();
		}

		@Test
		@DisplayName("3번: multiplicationTable")
		void table() {
			String[] lines = JavaHw1Basics.multiplicationTable(7);
			assertThat(lines).hasSize(9);
			assertThat(lines[0]).isEqualTo("7 x 1 = 7");
			assertThat(lines[8]).isEqualTo("7 x 9 = 63");
		}

		@Test
		@DisplayName("4번: secondLargest")
		void secondLargest() {
			assertThat(JavaHw1Basics.secondLargest(new int[] {3, 7, 7, 5})).isEqualTo(5);
			assertThat(JavaHw1Basics.secondLargest(new int[] {-1, -5})).isEqualTo(-5);
			assertThatThrownBy(() -> JavaHw1Basics.secondLargest(new int[] {4, 4})).isInstanceOf(IllegalArgumentException.class);
		}

		@Test
		@DisplayName("5번: reversed — 새 배열")
		void reversed() {
			int[] original = {1, 2, 3};
			int[] result = JavaHw1Basics.reversed(original);
			assertThat(result).containsExactly(3, 2, 1);
			assertThat(original).as("원래 배열은 그대로").containsExactly(1, 2, 3);
			assertThat(result).isNotSameAs(original);
		}

		@Test
		@DisplayName("6번: isPrime")
		void isPrime() {
			List<Integer> primes = new ArrayList<>();
			for (int n = -3; n <= 30; n++) {
				if (JavaHw1Basics.isPrime(n)) {
					primes.add(n);
				}
			}
			assertThat(primes).containsExactly(2, 3, 5, 7, 11, 13, 17, 19, 23, 29);
			assertThat(JavaHw1Basics.isPrime(7919)).isTrue();
		}

		@Test
		@DisplayName("7번: gcd")
		void gcd() {
			assertThat(JavaHw1Basics.gcd(12, 18)).isEqualTo(6);
			assertThat(JavaHw1Basics.gcd(17, 5)).isEqualTo(1);
			assertThat(JavaHw1Basics.gcd(9, 0)).isEqualTo(9);
		}
	}

	@Nested
	@DisplayName("과제 2 (08~12장)")
	class Oop {

		@Test
		@DisplayName("1번: 캡슐화 — 잔액은 private")
		void encapsulation() {
			assertThat(Arrays.stream(HwBankAccount.class.getDeclaredFields())
					.filter(f -> !Modifier.isStatic(f.getModifiers()))
					.allMatch(f -> Modifier.isPrivate(f.getModifiers())))
				.as("인스턴스 필드는 모두 private 이어야 해요")
				.isTrue();
			HwBankAccount a = new HwBankAccount("민준");
			assertThat(a.getOwner()).isEqualTo("민준");
			assertThat(a.getBalance()).isZero();
		}

		@Test
		@DisplayName("1번: 입금 · 출금")
		void depositWithdraw() {
			HwBankAccount a = new HwBankAccount("서연");
			a.deposit(10_000);
			assertThat(a.withdraw(3_000)).isTrue();
			assertThat(a.getBalance()).isEqualTo(7_000);
			assertThat(a.withdraw(8_000)).as("잔액 부족").isFalse();
			assertThat(a.getBalance()).isEqualTo(7_000);
			assertThatThrownBy(() -> a.deposit(0)).isInstanceOf(IllegalArgumentException.class);
			assertThatThrownBy(() -> a.withdraw(-1)).isInstanceOf(IllegalArgumentException.class);
		}

		@Test
		@DisplayName("2번: static 계좌 번호")
		void numbering() {
			int before = HwBankAccount.createdCount();
			HwBankAccount a = new HwBankAccount("a");
			HwBankAccount b = new HwBankAccount("b");
			assertThat(HwBankAccount.createdCount()).isEqualTo(before + 2);
			int na = Integer.parseInt(a.getNumber().replace("ACC-", ""));
			assertThat(a.getNumber()).startsWith("ACC-");
			assertThat(b.getNumber()).isEqualTo("ACC-" + (na + 1));
		}

		@Test
		@DisplayName("3번: 상속 — 적금 이자와 출금 한도")
		void savings() {
			HwSavingsAccount s = new HwSavingsAccount("지호", 0.03);
			assertThat(s).isInstanceOf(HwBankAccount.class);
			s.deposit(1_000_005);
			s.addInterest();
			assertThat(s.getBalance()).isEqualTo(1_030_005); // 1,000,005 × 0.03 = 30,000.15 → 30,000
			assertThat(s.withdraw(100_001)).as("10만 원 넘게는 못 빼요").isFalse();
			assertThat(s.withdraw(100_000)).isTrue();
			assertThat(s.getBalance()).isEqualTo(930_005);
			HwBankAccount asParent = s; // 부모 타입으로 불러도 자식 규칙이 적용돼야 해요 (다형성)
			assertThat(asParent.withdraw(200_000)).isFalse();
		}

		@Test
		@DisplayName("4번: 인터페이스 · 다형성")
		void shapes() {
			HwShape c = new HwCircle(2);
			HwShape r = new HwRectangle(3, 4);
			assertThat(c.area()).isCloseTo(Math.PI * 4, within(1e-9));
			assertThat(r.area()).isEqualTo(12.0);
			assertThat(List.of(c.name(), r.name())).containsExactly("원", "사각형");
			assertThat(HwShape.totalArea(List.of(c, r, new HwRectangle(1, 1)))).isCloseTo(Math.PI * 4 + 13, within(1e-9));
		}
	}

	@Nested
	@DisplayName("과제 3 (13~18장)")
	class Core {

		@Test
		@DisplayName("1번: isPalindrome")
		void palindrome() {
			assertThat(JavaHw3Core.isPalindrome("Never odd or even")).isTrue();
			assertThat(JavaHw3Core.isPalindrome("기러기")).isTrue();
			assertThat(JavaHw3Core.isPalindrome("Hello")).isFalse();
		}

		@Test
		@DisplayName("2번: initials")
		void initials() {
			assertThat(JavaHw3Core.initials(" kim  min  jun ")).isEqualTo("KMJ");
			assertThat(JavaHw3Core.initials("java")).isEqualTo("J");
		}

		@Test
		@DisplayName("3번: parseAge — 예외 바꿔 던지기")
		void parseAge() {
			assertThat(JavaHw3Core.parseAge("17")).isEqualTo(17);
			assertThatThrownBy(() -> JavaHw3Core.parseAge("열일곱"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("숫자가 아니에요: 열일곱")
				.hasCauseInstanceOf(NumberFormatException.class);
			assertThatThrownBy(() -> JavaHw3Core.parseAge("200"))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessage("나이 범위: 200");
		}

		@Test
		@DisplayName("4번: wordCount — 정렬된 Map")
		void wordCount() {
			Map<String, Integer> m = JavaHw3Core.wordCount("b a B  c a");
			assertThat(m).containsExactly(Map.entry("a", 2), Map.entry("b", 2), Map.entry("c", 1));
		}

		@Test
		@DisplayName("5번: uniqueSorted")
		void uniqueSorted() {
			List<Integer> original = new ArrayList<>(List.of(5, 1, 5, 3, 1));
			assertThat(JavaHw3Core.uniqueSorted(original)).containsExactly(1, 3, 5);
			assertThat(original).containsExactly(5, 1, 5, 3, 1);
		}

		@Test
		@DisplayName("6번: 제네릭 maxOf")
		void maxOf() {
			assertThat(JavaHw3Core.maxOf(List.of(3, 9, 2))).isEqualTo(9);
			assertThat(JavaHw3Core.maxOf(List.of("사과", "바나나"))).isEqualTo("사과");
			assertThat(JavaHw3Core.maxOf(List.of(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 25)))).isEqualTo(LocalDate.of(2026, 12, 25));
			assertThatThrownBy(() -> JavaHw3Core.maxOf(List.<Integer>of())).isInstanceOf(IllegalArgumentException.class);
		}

		@Test
		@DisplayName("7번: equals · hashCode")
		void student() {
			HwStudent a = new HwStudent(2301, "김민준");
			HwStudent b = new HwStudent(2301, "김민준(전학)");
			assertThat(a).isEqualTo(b);
			assertThat(a.hashCode()).isEqualTo(b.hashCode());
			assertThat(a).isNotEqualTo(new HwStudent(2302, "김민준"));
			assertThat(a).isNotEqualTo(null);
			Set<HwStudent> set = new HashSet<>(List.of(a, b, new HwStudent(2302, "이서연")));
			assertThat(set).as("HashSet 에서 같은 학번은 하나로").hasSize(2);
			assertThat(a).hasToString("Student(2301, 김민준)");
		}

		@Test
		@DisplayName("8번: enum")
		void gradeEnum() {
			assertThat(HwGrade.B.getMinScore()).isEqualTo(80);
			assertThat(HwGrade.of(85)).isEqualTo(HwGrade.B);
			assertThat(HwGrade.of(90)).isEqualTo(HwGrade.A);
			assertThat(HwGrade.of(30)).isEqualTo(HwGrade.F);
			assertThatThrownBy(() -> HwGrade.of(101)).isInstanceOf(IllegalArgumentException.class);
		}

		@Test
		@DisplayName("9번: record")
		void record() {
			HwBook b = new HwBook("자바의 정석", "남궁성", "IT", 30000);
			HwBook cheaper = b.withPrice(25000);
			assertThat(cheaper).isEqualTo(new HwBook("자바의 정석", "남궁성", "IT", 25000));
			assertThat(b.price()).isEqualTo(30000);
			assertThatThrownBy(() -> new HwBook(" ", "a", "IT", 1)).isInstanceOf(IllegalArgumentException.class);
			assertThatThrownBy(() -> new HwBook(null, "a", "IT", 1)).isInstanceOf(IllegalArgumentException.class);
			assertThatThrownBy(() -> new HwBook("a", "a", "IT", -1)).isInstanceOf(IllegalArgumentException.class);
		}
	}

	@Nested
	@DisplayName("과제 4 (19~24장)")
	class Modern {

		final List<HwBook> books = List.of(
				new HwBook("클린 코드", "로버트 마틴", "IT", 33000),
				new HwBook("어린 왕자", "생텍쥐페리", "소설", 9800),
				new HwBook("자바의 정석", "남궁성", "IT", 30000),
				new HwBook("데미안", "헤르만 헤세", "소설", 9800),
				new HwBook("자바의 정석 기초편", "남궁성", "IT", 25000));

		@Test
		@DisplayName("1번: Comparator")
		void comparator() {
			List<String> titles = books.stream().sorted(JavaHw4Modern.byPriceThenTitle()).map(HwBook::title).toList();
			assertThat(titles).containsExactly("데미안", "어린 왕자", "자바의 정석 기초편", "자바의 정석", "클린 코드");
		}

		@Test
		@DisplayName("2번: titlesCheaperThan")
		void cheaper() {
			assertThat(JavaHw4Modern.titlesCheaperThan(books, 30000)).containsExactly("데미안", "어린 왕자", "자바의 정석 기초편");
		}

		@Test
		@DisplayName("3번: averagePriceByCategory")
		void average() {
			Map<String, Double> avg = JavaHw4Modern.averagePriceByCategory(books);
			assertThat(avg).hasSize(2);
			assertThat(avg.get("IT")).isCloseTo(29333.33, within(0.01));
			assertThat(avg.get("소설")).isEqualTo(9800.0);
		}

		@Test
		@DisplayName("4번: authorsJoined")
		void authors() {
			assertThat(JavaHw4Modern.authorsJoined(books)).isEqualTo("남궁성, 로버트 마틴, 생텍쥐페리, 헤르만 헤세");
		}

		@Test
		@DisplayName("5번: Optional")
		void optional() {
			assertThat(JavaHw4Modern.findByTitle(books, "데미안")).map(HwBook::author).contains("헤르만 헤세");
			assertThat(JavaHw4Modern.findByTitle(books, "없는 책")).isEmpty();
			assertThat(JavaHw4Modern.priceOf(books, "클린 코드")).isEqualTo(33000);
			assertThat(JavaHw4Modern.priceOf(books, "없는 책")).isZero();
		}

		@Test
		@DisplayName("6번: 날짜")
		void dates() {
			assertThat(JavaHw4Modern.dueDate(LocalDate.of(2026, 12, 25))).isEqualTo(LocalDate.of(2027, 1, 8));
			assertThat(JavaHw4Modern.overdueDays(LocalDate.of(2026, 2, 27), LocalDate.of(2026, 3, 2))).isEqualTo(3);
			assertThat(JavaHw4Modern.overdueDays(LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 1))).isZero();
		}

		@Test
		@DisplayName("7번: 스레드 — 숫자가 사라지지 않게")
		void threads() throws InterruptedException {
			for (int round = 0; round < 3; round++) {
				assertThat(JavaHw4Modern.countWithThreads(8, 20_000)).isEqualTo(160_000);
			}
		}
	}
}
