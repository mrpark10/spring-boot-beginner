# 03. ⭐ null 안전 — NPE 를 컴파일할 때 잡기

## 🎯 이 장을 마치면
- `String` 과 `String?` 의 차이를 알아요
- `?.` (안전 호출), `?:` (엘비스), `!!`, `let` 을 상황에 맞게 써요
- 자바의 `Optional` 코드를 코틀린으로 바꿀 수 있어요

💻 실습: `./gradlew -q runKt -Pdemo=Kt03NullSafety`

> 💡 null 을 만든 토니 호어는 이걸 "**10억 달러짜리 실수**" 라고 불렀어요. 코틀린을 쓰는 가장 큰 이유가 이 장이에요.

---

## 1. 물음표 하나의 차이

```kotlin
val a: String = "안녕"
// val b: String = null       // ❌ 컴파일 에러: Null can not be a value of a non-null type String
val c: String? = null         // ⭕ 물음표 = "없을 수도 있어요"
```

| 타입 | null 가능? | 비유 |
|---|---|---|
| `String` | ❌ 절대 아님 | 항상 내용물이 든 상자 |
| `String?` | ⭕ | 빈 상자일 수도 있는 상자 |

```kotlin
// println(c.length)          // ❌ 컴파일 에러: c 가 null 일 수 있어요
if (c != null) {
    println(c.length)          // ⭕ if 로 검사하면 그 안에서는 String 취급 (스마트 캐스트)
}
```
자바라면 `c.length()` 가 컴파일은 되고 **실행할 때** 터져요. 코틀린은 **쓰는 순간** 빨간 줄이에요.

---

## 2. 예제로 익히기

```kotlin
data class Student(val name: String, val phone: String?)   // 전화번호는 없을 수도

fun findStudent(name: String): Student? =                  // 못 찾으면 null
    listOf(Student("철수", "010-1111-2222"), Student("영희", null)).find { it.name == name }
```

### ① `?.` 안전 호출 — null 이면 그냥 null
```kotlin
val student = findStudent("영희")
println("전화번호 길이: ${student?.phone?.length}")    // 3) 전화번호 길이: null
```
`student` 가 null 이면 → null, `phone` 이 null 이면 → null. **에러 없이** 끝까지 가요.
자바로 쓰면:
```java
Integer len = (student != null && student.getPhone() != null) ? student.getPhone().length() : null;
```

### ② `?:` 엘비스 연산자 — null 이면 대신 이것
```kotlin
val phone = student?.phone ?: "번호 없음"     // 4) 번호 없음
```
> 🕺 옆으로 보면 `?:` 가 엘비스 프레슬리 머리 모양이라서 붙은 이름이에요.

### ③ `?:` + `throw` / `return` — 스프링에서 제일 많이 쓰는 모양
```kotlin
fun phoneOf(name: String): String {
    val s = findStudent(name) ?: throw IllegalArgumentException("$name 학생이 없어요")
    return s.phone ?: "번호 없음"
}
// phoneOf("철수") → 010-1111-2222
// phoneOf("민수") → 예외: 민수 학생이 없어요
```
11장에서 이렇게 써요:
```kotlin
repository.findByIdOrNull(id) ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "${id}번 책이 없어요")
```

### ④ `!!` — "null 아니라고 내가 책임질게" 💣
```kotlin
val sure = findStudent("철수")!!.name     // 6) 철수
findStudent("민수")!!.name                // 💥 NullPointerException
```
> ⚠️ `!!` 는 코틀린이 준 안전장치를 스스로 푸는 거예요. **되도록 쓰지 마세요.** 코드에 `!!` 가 보이면 "여기 위험할 수 있음" 표시라고 생각하세요. 테스트 코드처럼 확실한 곳에서만.

### ⑤ `let` — null 아닐 때만 실행
```kotlin
findStudent("철수")?.phone?.let { println("문자 보내기 → $it") }   // 7) 문자 보내기 → 010-1111-2222
findStudent("영희")?.phone?.let { println("이건 실행 안 돼요") }    // (아무것도 안 나옴)
```
`it` = 그 null 아닌 값. (9장에서 `let` 을 더 자세히)

### ⑥ 목록과 null
```kotlin
val names = listOf("10", "abc", "7").map { it.toIntOrNull() }   // [10, null, 7]
println(names.filterNotNull())                                   // [10, 7]
```

---

## 3. 전체 실행 결과
```
1) 안녕, null
3) 전화번호 길이: null
4) 번호 없음
5) 010-1111-2222
5) 민수 학생이 없어요
6) 철수
7) 문자 보내기 → 010-1111-2222
8) [10, null, 7] → null 빼기: [10, 7]
```

---

## 4. 자바 Optional 과 비교

```java
// 자바
String title = bookRepository.findById(id)
        .map(Book::getTitle)
        .orElse("없음");
```
```kotlin
// 코틀린
val title = bookRepository.findByIdOrNull(id)?.title ?: "없음"
```
코틀린에선 `Optional` 대신 **`T?` 타입** 을 써요. 더 짧고, 컴파일러가 검사해 줘요.

---

## 5. 언제 무엇을?

| 상황 | 쓰는 것 |
|---|---|
| null 이면 그냥 넘어가도 됨 | `a?.b` |
| null 이면 기본값 | `a ?: 기본값` |
| null 이면 에러(404 등) | `a ?: throw ...` |
| null 이면 함수 끝내기 | `val x = a ?: return` |
| null 아닐 때만 뭔가 하기 | `a?.let { ... }` |
| 절대 null 일 리 없음 (테스트 등) | `a!!` (최후의 수단) |

---

## ⚠️ 자주 하는 실수

| 실수 | 문제 |
|---|---|
| 모든 타입에 `?` 붙이기 | null 검사 지옥. **정말 없을 수 있을 때만** `?` |
| `!!` 남발 | 자바와 똑같이 NPE |
| `if (x != null) x.length` 를 `var` 에 | `var` 는 그 사이 다른 스레드가 바꿀 수 있어서 스마트 캐스트가 안 될 때가 있어요 → `val` 로 받거나 `?.let` |
| 자바 메서드 반환값을 그냥 믿기 | 자바는 null 정보가 없어요 → 13장 "플랫폼 타입" |

---

## ✏️ 연습문제

**1.** `val nickname: String? = null` 일 때 아래 값은?
① `nickname?.length` ② `nickname?.length ?: 0` ③ `nickname ?: "손님"`

<details>
<summary>정답 보기</summary>

① `null` ② `0` ③ `"손님"`
</details>

**2.** 아래 자바 코드를 코틀린 한 줄로.
```java
String city = (member != null && member.getAddress() != null) ? member.getAddress().getCity() : "미입력";
```

<details>
<summary>정답 보기</summary>

```kotlin
val city = member?.address?.city ?: "미입력"
```
</details>

**3.** 회원을 못 찾으면 `IllegalStateException("회원 없음")` 을 던지고, 찾으면 이름을 돌려주는 함수를 엘비스로 쓰세요. (`findMember(id: Long): Member?` 가 있다고 해요)

<details>
<summary>정답 보기</summary>

```kotlin
fun memberName(id: Long): String = (findMember(id) ?: throw IllegalStateException("회원 없음")).name
// 또는
fun memberName(id: Long): String {
    val member = findMember(id) ?: throw IllegalStateException("회원 없음")
    return member.name
}
```
</details>

**4.** `listOf("a@b.com", null, "c@d.com", null)` 에서 null 을 빼고 대문자로 바꾼 목록은?

<details>
<summary>정답 보기</summary>

```kotlin
listOf("a@b.com", null, "c@d.com", null).filterNotNull().map { it.uppercase() }
// [A@B.COM, C@D.COM]
```
`mapNotNull { it?.uppercase() }` 로 한 번에 해도 돼요.
</details>

---

## ✅ 정리
- `String` = 절대 null 아님, `String?` = null 가능. 검사는 **컴파일러가**
- `?.` null 이면 null / `?:` null 이면 대신 / `!!` 위험 / `?.let { }` null 아닐 때만
- 스프링 단골: `findByIdOrNull(id) ?: throw ...`
- `Optional` 대신 `T?`

---

👈 [02. 변수와 타입](02-변수와타입.md) · 👉 다음: [04. 함수](04-함수.md)
