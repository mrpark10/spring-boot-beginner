package com.example.demo.kotlinbasics

/*
 * ===== 코틀린 6장: 클래스와 객체 =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt06Classes
 *
 * 자바에서 필드 + 생성자 + getter + setter 로 30줄이던 클래스가 한 줄이 돼요.
 */

// 1) 주 생성자: 클래스 이름 옆 괄호 안에 val/var 를 쓰면 "필드 + 생성자 + getter(+setter)" 를 한 번에
class Book(val title: String, var stock: Int) {

    // init: 생성자에서 실행할 코드 (검사 등)
    init {
        require(stock >= 0) { "재고는 0 이상이어야 해요" }   // 어기면 IllegalArgumentException
    }

    // 계산되는 프로퍼티 (getter 를 직접 만든 것과 같아요)
    val available: Boolean
        get() = stock > 0

    fun borrow() {
        check(available) { "'$title' 재고가 없어요" }          // 어기면 IllegalStateException
        stock--
    }
}

// 2) data class: 값을 담는 그릇. equals, hashCode, toString, copy 를 자동으로 (자바 record 와 비슷)
data class Point(val x: Int, val y: Int)

// 3) setter 를 숨기기: 밖에서는 읽기만, 안에서만 바꾸기
class Counter {
    var count: Int = 0
        private set

    fun increase() { count++ }
}

// 4) object: 딱 하나만 있는 객체 (싱글톤). new 할 필요 없이 바로 써요
object IdGenerator {
    private var next = 1L
    fun nextId(): Long = next++
}

// 5) companion object: 클래스에 붙은 "static" 같은 것 — 만드는 함수(팩토리)를 둘 때 자주 써요
class Member private constructor(val id: Long, val name: String) {
    companion object {
        fun create(name: String) = Member(IdGenerator.nextId(), name)
    }
}

// 6) enum class
enum class Grade(val label: String) {
    BASIC("일반"), VIP("우수");

    fun isVip() = this == VIP
}

fun main() {
    val book = Book("코틀린 입문", 1)          // new 가 없어요!
    println("1) ${book.title} 재고 ${book.stock}, 빌릴 수 있나? ${book.available}")
    book.borrow()
    println("1) 빌린 뒤 재고 ${book.stock}, 빌릴 수 있나? ${book.available}")
    println("1) " + runCatching { book.borrow() }.exceptionOrNull()?.message)
    println("1) " + runCatching { Book("x", -1) }.exceptionOrNull()?.message)

    val p1 = Point(1, 2)
    val p2 = Point(1, 2)
    println("2) $p1, 같나? ${p1 == p2}")       // Point(x=1, y=2), true
    val moved = p1.copy(y = 10)                // 일부만 바꾼 복사본
    val (x, y) = moved                         // 구조 분해
    println("2) copy → $moved, x=$x y=$y")

    val counter = Counter()
    counter.increase(); counter.increase()
    // counter.count = 100                     // ❌ private set
    println("3) ${counter.count}")

    println("5) ${Member.create("철수").id}, ${Member.create("영희").id}")
    println("6) ${Grade.VIP.label} ${Grade.VIP.isVip()} / ${Grade.valueOf("BASIC").label}")
}
