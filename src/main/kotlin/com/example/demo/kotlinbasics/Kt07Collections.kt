package com.example.demo.kotlinbasics

/*
 * ===== 코틀린 7장: 컬렉션과 람다 =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt07Collections
 *
 * 백엔드 코드의 절반은 "목록을 거르고, 바꾸고, 모으기" 예요. 코틀린은 이게 정말 편해요.
 */

data class LibraryBook(val title: String, val category: String, val price: Int, val stock: Int)

val books = listOf(
    LibraryBook("자바의 정석", "IT", 30000, 3),
    LibraryBook("코틀린 인 액션", "IT", 36000, 0),
    LibraryBook("아몬드", "소설", 12000, 2),
    LibraryBook("불편한 편의점", "소설", 14000, 3),
    LibraryBook("사피엔스", "역사", 22000, 1),
)

fun main() {
    // 1) 읽기 전용 vs 바꿀 수 있는 목록
    val fixed = listOf(1, 2, 3)               // List: add 없음
    val changeable = mutableListOf(1, 2, 3)   // MutableList
    changeable.add(4)
    println("1) $fixed / $changeable")

    // 2) 람다: { 매개변수 -> 내용 }. 매개변수가 하나면 it 으로 부를 수 있어요
    val cheap = books.filter { it.price < 20000 }          // 거르기
    val titles = cheap.map { it.title }                    // 바꾸기
    println("2) 2만원 미만: $titles")

    // 3) 자주 쓰는 함수들
    println("3) 재고 있는 책 수: ${books.count { it.stock > 0 }}")
    println("3) 총 재고: ${books.sumOf { it.stock }}")
    println("3) 가장 비싼 책: ${books.maxBy { it.price }.title}")
    println("3) 가격순: ${books.sortedBy { it.price }.map { it.title }}")
    println("3) 비싼순 2권: ${books.sortedByDescending { it.price }.take(2).map { it.title }}")
    println("3) 품절 있나? ${books.any { it.stock == 0 }}, 전부 1만원 이상? ${books.all { it.price >= 10000 }}")
    println("3) '아' 로 시작: ${books.find { it.title.startsWith("아") }?.title}")

    // 4) 묶기 (SQL 의 GROUP BY 와 똑같아요 — 데이터베이스 3장)
    val byCategory: Map<String, List<LibraryBook>> = books.groupBy { it.category }
    byCategory.forEach { (category, list) ->
        println("4) $category: ${list.size}권, 평균 ${list.map { it.price }.average().toInt()}원")
    }

    // 5) Map
    val stockMap = books.associate { it.title to it.stock }    // "제목" to 재고 → Pair
    println("5) 아몬드 재고: ${stockMap["아몬드"]}, 없는 책: ${stockMap["없는책"] ?: 0}")
    val scores = mutableMapOf("철수" to 80)
    scores["영희"] = 95
    println("5) $scores")

    // 6) Set: 중복 없음
    println("6) 분야: ${books.map { it.category }.toSet()}")

    // 7) 이어 붙이기 (체이닝) — 읽는 순서 = 실행 순서
    val report = books
        .filter { it.stock > 0 }
        .sortedByDescending { it.price }
        .joinToString(separator = ", ", prefix = "[", postfix = "]") { "${it.title}(${it.price})" }
    println("7) $report")

    // 8) 자바 스트림과 비교
    //    자바:   books.stream().filter(b -> b.stock() > 0).map(LibraryBook::title).collect(Collectors.toList())
    //    코틀린: books.filter { it.stock > 0 }.map { it.title }
}
