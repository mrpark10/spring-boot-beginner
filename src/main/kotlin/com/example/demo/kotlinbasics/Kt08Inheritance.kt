package com.example.demo.kotlinbasics

/*
 * ===== 코틀린 8장: 상속 · 인터페이스 · sealed =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt08Inheritance
 *
 * 코틀린 클래스는 기본이 final (상속 금지)! 상속하게 하려면 open 을 붙여요.
 * (스프링이 프록시를 만들려면 상속이 필요해서 → 9장의 kotlin-spring 플러그인이 자동으로 open 해 줘요)
 */

// 1) open + override
open class Animal(val name: String) {
    open fun sound() = "..."
    fun introduce() = "$name: ${sound()}"
}

class Dog(name: String) : Animal(name) {      // : 부모(생성자 인자)
    override fun sound() = "멍멍"
}

// 2) 인터페이스 (기본 구현도 가능)
interface Notifier {
    fun send(message: String): String
    fun sendAll(messages: List<String>) = messages.map { send(it) }   // 기본 구현
}

class EmailNotifier : Notifier {
    override fun send(message: String) = "[이메일] $message"
}

class SmsNotifier : Notifier {
    override fun send(message: String) = "[문자] $message"
}

// 3) sealed class: "결과는 딱 이 몇 가지뿐" 이라고 정해 두기
//    when 에서 하나라도 빠뜨리면 컴파일 에러! → 처리 누락을 막아요
sealed interface LoanResult {
    data class Success(val dueDate: String) : LoanResult
    data class OutOfStock(val title: String) : LoanResult
    data object LimitExceeded : LoanResult
}

fun borrowBook(title: String, stock: Int, myLoans: Int): LoanResult = when {
    myLoans >= 3 -> LoanResult.LimitExceeded
    stock <= 0 -> LoanResult.OutOfStock(title)
    else -> LoanResult.Success("2026-12-15")
}

fun message(result: LoanResult): String = when (result) {   // else 가 필요 없어요 (모든 경우를 다 썼으니까)
    is LoanResult.Success -> "대출 완료! ${result.dueDate} 까지"
    is LoanResult.OutOfStock -> "'${result.title}' 은(는) 모두 대출 중"
    LoanResult.LimitExceeded -> "3권까지만 빌릴 수 있어요"
}

// 4) 추상 클래스
abstract class Shape {
    abstract fun area(): Double
    override fun toString() = "${this::class.simpleName}(넓이=${"%.1f".format(area())})"
}

class Circle(private val r: Double) : Shape() {
    override fun area() = Math.PI * r * r
}

class Rect(private val w: Double, private val h: Double) : Shape() {
    override fun area() = w * h
}

fun main() {
    println("1) ${Dog("바둑이").introduce()} / ${Animal("무언가").introduce()}")

    val notifiers: List<Notifier> = listOf(EmailNotifier(), SmsNotifier())
    notifiers.forEach { println("2) " + it.send("주문 완료")) }
    println("2) " + EmailNotifier().sendAll(listOf("a", "b")))

    println("3) " + message(borrowBook("아몬드", 2, 0)))
    println("3) " + message(borrowBook("아몬드", 0, 0)))
    println("3) " + message(borrowBook("아몬드", 2, 3)))

    println("4) " + listOf(Circle(1.0), Rect(2.0, 3.0)))
}
