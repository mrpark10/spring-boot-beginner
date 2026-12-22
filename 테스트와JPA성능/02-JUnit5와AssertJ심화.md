# 02. JUnit 5 와 AssertJ 심화 — 적게 쓰고 많이 확인하기

## 🎯 이 장을 마치면
- `@ParameterizedTest` 로 같은 테스트를 값만 바꿔 여러 번 돌려요
- `@Nested` 로 상황별 테스트를 묶어요
- AssertJ 의 `extracting`, `tuple`, `SoftAssertions`, 예외 검증을 써요

💻 코드: `src/test/java/com/example/demo/perf/JUnitAdvancedTest.java`
▶ `./gradlew test --tests '*JUnitAdvancedTest*'` → 11개 통과

---

## 1. @ParameterizedTest — 값만 바꿔서 여러 번

경계값을 확인하려고 테스트 메서드를 4개 복사하지 마세요.
```java
@ParameterizedTest(name = "{0} 에 확인하면 연체? {1}")
@CsvSource({
        "2026-12-14, false",
        "2026-12-15, false",     // 반납 기한 당일
        "2026-12-16, true",      // 하루 지남
        "2027-01-01, true"
})
void 연체_판단(LocalDate today, boolean expected) {
    assertThat(newLoan().isOverdue(today)).isEqualTo(expected);
}
```
- 12월 1일 대출 + 14일 = 기한 12월 15일. 기한 **당일은 연체 아님**, 다음 날부터 연체 — 경계값이 한눈에
- `"2026-12-14"` 글자를 JUnit 이 `LocalDate` 로 알아서 바꿔 줘요
- IntelliJ 테스트 결과에 `2026-12-16 에 확인하면 연체? true` 처럼 줄마다 따로 보여요

| 값 공급 | 쓰는 법 |
|---|---|
| `@ValueSource(ints = {0, -1, -100})` | 값 하나짜리 |
| `@CsvSource({"a, 1", "b, 2"})` | 여러 칸 |
| `@NullAndEmptySource` | null 과 "" 를 자동으로 (빈칸 검증에 딱) |
| `@EnumSource(Role.class)` | enum 값 전부 |
| `@MethodSource("이름")` | 복잡한 값은 메서드가 `Stream<Arguments>` 로 |

```java
@ParameterizedTest
@ValueSource(ints = {0, -1, -100})
void 재고가_없으면_대출할_수_없다(int stock) {
    Book book = new Book("품절", "저자", 1000, Math.max(stock, 0));
    assertThatThrownBy(book::decreaseStock).isInstanceOf(IllegalStateException.class);
}
```

---

## 2. @Nested — 상황별로 묶기

```java
@Nested
@DisplayName("반납한 대출은")
class Returned {

    @Test
    void 연체가_아니다() { ... }

    @Test
    void 두_번_반납할_수_없다() { ... }
}
```
결과 화면이 이렇게 읽혀요:
```
2장 — JUnit 5 심화
 └ 반납한 대출은
     ├ 연체가_아니다 ✅
     └ 두_번_반납할_수_없다 ✅
```
"~일 때 → ~한다" 를 구조로 표현해서 테스트가 곧 명세서가 돼요.

---

## 3. AssertJ 심화

### 목록을 칸별로 — extracting + tuple
```java
assertThat(books)
        .hasSize(2)
        .extracting(BookResponse::title, BookResponse::available)
        .containsExactly(tuple("자바의 정석", true), tuple("품절 책", false));
```
for 문으로 하나씩 꺼내 확인할 필요가 없어요.

| 목록 검증 | 뜻 |
|---|---|
| `containsExactly(a, b)` | 정확히 이 순서로 이것만 |
| `containsExactlyInAnyOrder(a, b)` | 순서 상관없이 이것만 |
| `contains(a)` | 이게 들어 있음 |
| `doesNotContain(a)` | 안 들어 있음 |
| `allMatch(x -> ...)` / `anyMatch` | 전부 / 하나라도 조건 만족 |
| `isSortedAccordingTo(comparator)` | 정렬돼 있나 |

### 예외 검증
```java
assertThatThrownBy(() -> loan.giveBack(LocalDate.of(2026, 12, 21)))
        .isInstanceOf(IllegalStateException.class)
        .hasMessageContaining("이미 반납");
```

### 여러 개를 한 번에 — SoftAssertions
```java
SoftAssertions.assertSoftly(soft -> {
    soft.assertThat(r.title()).isEqualTo("자바의 정석");
    soft.assertThat(r.price()).isPositive();
    soft.assertThat(r.stock()).isBetween(1, 10);
});
```
보통 assert 는 **첫 실패에서 멈춰요.** SoftAssertions 는 끝까지 다 확인하고 실패를 **한꺼번에** 보여 줘서, 고치고-돌리고를 덜 반복해요.

### 실패 메시지를 친절하게 — as()
```java
assertThat(queries).as("대출 1번 + 회원 10명을 하나씩").isEqualTo(11);
// 실패하면:  [대출 1번 + 회원 10명을 하나씩] expected: 11 but was: 13
```
이 저장소의 과제 채점기는 모두 `as()` 로 "무엇을 확인하는지" 적어 뒀어요.

---

## 4. 그 밖에 자주 쓰는 것

| 기능 | 쓰는 법 |
|---|---|
| 테스트 이름 | `@DisplayName("2번: ...")` 또는 한글 메서드 이름 |
| 전후 처리 | `@BeforeEach` / `@AfterEach` / `@BeforeAll`(static) |
| 잠깐 끄기 | `@Disabled("이유")` — 이유를 꼭! |
| 시간 제한 | `@Timeout(2)` — 2초 넘으면 실패 |
| 조건부 | `@EnabledOnOs(MAC)`, `@EnabledIfEnvironmentVariable` |
| 태그 | `@Tag("homework")` — 이 저장소는 과제 채점기를 이걸로 분리 |
| 임시 폴더 | `@TempDir Path dir` |

---

## ✏️ 연습문제

**1.** 이메일 검증 함수 `isValidEmail` 을 `"a@b.com"`, `"x@y.co.kr"` 는 true, `""`, `"abc"`, `"@b.com"` 은 false 로 확인하는 파라미터 테스트를 쓰세요.

<details>
<summary>정답 보기</summary>

```java
@ParameterizedTest
@CsvSource({"a@b.com, true", "x@y.co.kr, true", "'', false", "abc, false", "@b.com, false"})
void 이메일_검증(String email, boolean expected) {
    assertThat(isValidEmail(email)).isEqualTo(expected);
}
```
(빈 글자는 `''` 로 써요. `@NullAndEmptySource` 를 함께 써도 좋아요)
</details>

**2.** `List<BookResponse>` 에서 제목만 꺼내 "가격 싼 순" 인지 확인하려면?

<details>
<summary>정답 보기</summary>

```java
assertThat(books).extracting(BookResponse::price).isSorted();
// 제목 순서까지: assertThat(books).extracting(BookResponse::title).containsExactly("A", "B", "C");
```
</details>

**3.** SoftAssertions 를 쓰면 좋은 상황과, 쓰지 않는 게 나은 상황은?

<details>
<summary>정답 보기</summary>

좋은 상황: 한 객체의 여러 칸을 확인할 때 (응답 DTO). 나은 상황: 앞 단계가 실패하면 뒤가 의미 없을 때 (null 이면 다음 칸 확인이 NPE) — 그땐 일반 assert 로 먼저 멈추는 게 나아요.
</details>

---

## ✅ 정리
- `@ParameterizedTest` + `@CsvSource/@ValueSource/@MethodSource` = 경계값을 한 번에
- `@Nested` + `@DisplayName` = 상황별 구조 → 테스트가 명세서
- AssertJ: `extracting + tuple`, `containsExactly`, `assertThatThrownBy`, `SoftAssertions`, `as()`

---

👈 [01. 좋은 테스트란?](01-좋은테스트란.md) · 👉 다음: [03. Mockito](03-Mockito.md)
