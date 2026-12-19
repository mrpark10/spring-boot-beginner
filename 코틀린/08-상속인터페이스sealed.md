# 08. 상속 · 인터페이스 · sealed — "경우의 수" 를 컴파일러가 세게

## 🎯 이 장을 마치면
- 코틀린 클래스가 **기본 final** 인 이유와 `open` 을 알아요
- 인터페이스와 추상 클래스를 써요
- **sealed** 로 "결과는 이 몇 가지뿐" 을 정하고, `when` 에서 빠뜨림을 컴파일러가 잡게 해요

💻 실습: `./gradlew -q runKt -Pdemo=Kt08Inheritance`

---

## 1. 기본은 상속 금지 — open

```kotlin
open class Animal(val name: String) {
    open fun sound() = "..."
    fun introduce() = "$name: ${sound()}"
}

class Dog(name: String) : Animal(name) {     // 콜론(:) 으로 상속, 부모 생성자 호출
    override fun sound() = "멍멍"            // override 필수
}
// 1) 바둑이: 멍멍 / 무언가: ...
```

| 자바 | 코틀린 |
|---|---|
| 기본: 상속 가능 | 기본: **final** (상속 불가) |
| `final class` 로 막음 | `open class` 로 열어 줌 |
| `@Override` (선택) | `override` (필수 키워드) |
| `extends Animal` | `: Animal(name)` |

> 🤔 **왜 기본이 final?** "상속을 염두에 두고 설계하지 않은 클래스를 상속하면 깨지기 쉽다" (『이펙티브 자바』) 는 교훈을 언어 기본값으로 만든 거예요.

> ⚠️ **스프링과 부딪히는 지점!** 스프링은 `@Transactional`, `@Service` 클래스를 **상속해서 프록시** 를 만들어요. final 이면 못 만들어요. 그래서 `kotlin-spring` 플러그인이 스프링 스티커가 붙은 클래스를 **자동으로 open** 해 줘요 (10장). JPA 엔티티는 `kotlin-jpa` 플러그인이요 (11장).

---

## 2. 인터페이스

```kotlin
interface Notifier {
    fun send(message: String): String
    fun sendAll(messages: List<String>) = messages.map { send(it) }   // 기본 구현도 OK
}

class EmailNotifier : Notifier {             // 인터페이스는 괄호 없이
    override fun send(message: String) = "[이메일] $message"
}
class SmsNotifier : Notifier {
    override fun send(message: String) = "[문자] $message"
}

val notifiers: List<Notifier> = listOf(EmailNotifier(), SmsNotifier())
notifiers.forEach { println(it.send("주문 완료")) }
// [이메일] 주문 완료
// [문자] 주문 완료
```
스프링 강의 6강의 DI(`MessageFormatter` 인터페이스 + 구현 여러 개)와 똑같은 구조예요.

| | 클래스 상속 | 인터페이스 |
|---|---|---|
| 몇 개? | 하나만 | 여러 개 |
| 문법 | `: Parent()` (괄호 = 생성자 호출) | `: Notifier` (괄호 없음) |
| 상태(필드) | ⭕ | ❌ (프로퍼티 선언만) |

---

## 3. 추상 클래스

```kotlin
abstract class Shape {
    abstract fun area(): Double
    override fun toString() = "${this::class.simpleName}(넓이=${"%.1f".format(area())})"
}
class Circle(private val r: Double) : Shape() { override fun area() = Math.PI * r * r }
class Rect(private val w: Double, private val h: Double) : Shape() { override fun area() = w * h }
// [Circle(넓이=3.1), Rect(넓이=6.0)]
```
`abstract` 는 자동으로 open 이에요.

---

## 4. ⭐ sealed — 경우의 수를 닫아 두기

대출 결과가 "성공 / 재고 없음 / 권수 초과" **세 가지뿐** 이라고 해 봐요.

```kotlin
sealed interface LoanResult {
    data class Success(val dueDate: String) : LoanResult
    data class OutOfStock(val title: String) : LoanResult
    data object LimitExceeded : LoanResult          // 담을 값이 없으면 object
}

fun borrowBook(title: String, stock: Int, myLoans: Int): LoanResult = when {
    myLoans >= 3 -> LoanResult.LimitExceeded
    stock <= 0 -> LoanResult.OutOfStock(title)
    else -> LoanResult.Success("2026-12-15")
}

fun message(result: LoanResult): String = when (result) {      // else 가 없어요!
    is LoanResult.Success -> "대출 완료! ${result.dueDate} 까지"
    is LoanResult.OutOfStock -> "'${result.title}' 은(는) 모두 대출 중"
    LoanResult.LimitExceeded -> "3권까지만 빌릴 수 있어요"
}
```
```
3) 대출 완료! 2026-12-15 까지
3) '아몬드' 은(는) 모두 대출 중
3) 3권까지만 빌릴 수 있어요
```

### 왜 좋아요?
- sealed 는 **같은 파일(모듈) 안에서만** 자식을 만들 수 있어서, 컴파일러가 자식 목록을 다 알아요
- 그래서 `when` 에서 **하나라도 빠뜨리면 컴파일 에러** 예요
- 나중에 `data class Reserved(...)` 를 추가하면? → `when` 을 쓴 모든 곳이 빨간 줄 → **처리 누락이 불가능**

```kotlin
// LoanResult 에 Reserved 를 추가했는데 message() 를 안 고치면:
// e: 'when' expression must be exhaustive. Add the 'is Reserved' branch or an 'else' branch.
```

> 💡 예외(`throw`)로 실패를 알리는 대신 **결과 타입** 으로 돌려주는 방식이에요. 실패도 "평범한 결과" 로 다루니 흐름이 눈에 보여요. 스프링에서는 Service 가 sealed 결과를 돌려주고 Controller 가 `when` 으로 상태코드를 고르기도 해요.

```kotlin
// Controller 에서
return when (val result = loanService.borrow(...)) {
    is LoanResult.Success -> ResponseEntity.status(201).body(result)
    is LoanResult.OutOfStock -> ResponseEntity.status(409).body(ErrorBody("OUT_OF_STOCK"))
    LoanResult.LimitExceeded -> ResponseEntity.status(409).body(ErrorBody("LIMIT_EXCEEDED"))
}
```

---

## ⚠️ 자주 하는 실수

| 증상 | 원인 |
|---|---|
| `This type is final, so it cannot be extended.` | 부모에 `open` 빠짐 |
| `'sound' hides member of supertype` | 자식에 `override` 빠짐, 또는 부모 함수가 `open` 이 아님 |
| sealed 의 when 에 `else` 를 붙임 | 붙이면 새 자식이 생겨도 컴파일러가 못 잡아요 → **sealed 엔 else 쓰지 않기** |
| 스프링 `@Transactional` 이 안 먹음 | kotlin-spring 플러그인 없이 final 클래스 |

---

## ✏️ 연습문제

**1.** 아래 코드에서 에러가 나는 이유는?
```kotlin
class Parent
class Child : Parent()
```

<details>
<summary>정답 보기</summary>

`Parent` 가 기본 final 이라 상속할 수 없어요. `open class Parent` 로.
</details>

**2.** 로그인 결과를 sealed 로 만드세요: 성공(토큰), 비밀번호 틀림, 계정 잠김(풀리는 시각). 그리고 각각 HTTP 상태코드 숫자를 돌려주는 `when` 함수.

<details>
<summary>정답 보기</summary>

```kotlin
sealed interface LoginResult {
    data class Success(val token: String) : LoginResult
    data object WrongPassword : LoginResult
    data class Locked(val until: String) : LoginResult
}

fun statusOf(result: LoginResult) = when (result) {
    is LoginResult.Success -> 200
    LoginResult.WrongPassword -> 401
    is LoginResult.Locked -> 423
}
```
</details>

**3.** `Notifier` 에 `KakaoNotifier` 를 추가하세요. `send` 는 `"[카톡] 메시지"`.

<details>
<summary>정답 보기</summary>

```kotlin
class KakaoNotifier : Notifier {
    override fun send(message: String) = "[카톡] $message"
}
```
</details>

---

## ✅ 정리
- 코틀린 클래스는 **기본 final** → 상속하려면 `open`, 재정의는 `override`
- 상속 `: Parent()`, 인터페이스 `: Notifier`
- **sealed** = 자식 목록이 닫힌 타입. `when` 에서 빠뜨리면 컴파일 에러 → 처리 누락 방지
- 스프링·JPA 의 final 문제는 kotlin-spring / kotlin-jpa 플러그인이 해결

---

👈 [07. 컬렉션과 람다](07-컬렉션과람다.md) · 👉 다음: [09. 스코프 함수와 확장](09-스코프함수와확장.md)
