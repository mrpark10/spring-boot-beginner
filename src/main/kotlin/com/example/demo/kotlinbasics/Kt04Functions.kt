package com.example.demo.kotlinbasics

/*
 * ===== 코틀린 4장: 함수 =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt04Functions
 *
 *   fun 이름(매개변수: 타입): 반환타입 { ... }
 */

// 1) 기본 모양
fun add(a: Int, b: Int): Int {
    return a + b
}

// 2) 식이 하나면 = 로 짧게 (반환 타입도 추론)
fun multiply(a: Int, b: Int) = a * b

// 3) 반환값이 없으면 Unit (자바의 void). 생략 가능
fun hello(name: String) {
    println("안녕, $name")
}

// 4) 기본값 매개변수 — 자바처럼 오버로딩을 여러 개 만들 필요가 없어요
fun greet(name: String = "손님", emoji: String = "👋") = "$emoji 안녕하세요, $name!"

// 5) 개수가 정해지지 않은 매개변수 (vararg)
fun sumAll(vararg numbers: Int): Int = numbers.sum()

// 6) 확장 함수: 남의 클래스(String)에 내 함수를 붙인 것처럼
fun String.maskEmail(): String {
    val at = indexOf('@')                 // this.indexOf — this 는 그 문자열
    return if (at <= 1) this else this[0] + "*".repeat(at - 1) + substring(at)
}

// 7) 함수를 값처럼: 매개변수로 함수를 받기 (고차 함수, 7장에서 더)
fun calculate(a: Int, b: Int, op: (Int, Int) -> Int): Int = op(a, b)

fun main() {
    println("1) ${add(3, 5)}")
    println("2) ${multiply(4, 6)}")
    hello("철수")

    // 4) 기본값 + 이름 붙인 인자 (순서 상관없이, 읽기도 쉬워요)
    println("4) ${greet()}")
    println("4) ${greet("영희")}")
    println("4) ${greet(emoji = "🎉")}")
    println("4) ${greet(emoji = "🙇", name = "선생님")}")

    println("5) ${sumAll()} ${sumAll(1, 2, 3)}")
    println("6) ${"chulsoo@example.com".maskEmail()}")

    // 7) 람다: { 매개변수 -> 식 }
    println("7) ${calculate(10, 3) { x, y -> x - y }}")
    println("7) ${calculate(10, 3, ::multiply)}")   // 이미 있는 함수를 넘기기 (::함수이름)

    // 8) 함수 안의 함수 (지역 함수)
    fun isAdult(age: Int) = age >= 19
    println("8) 17살 성인? ${isAdult(17)}")
}
