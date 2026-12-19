package com.example.demo.kotlinbasics

/*
 * ===== 코틀린 5장: 조건과 반복 =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt05ControlFlow
 *
 * 코틀린에서 if 와 when 은 "값을 돌려주는 식" 이에요. 그래서 삼항연산자(a ? b : c)가 없어요.
 */

// when = 자바 switch 의 강화판. 값, 범위, 타입, 조건 무엇이든 OK
fun grade(score: Int): String = when (score) {
    in 90..100 -> "A"
    in 80..89 -> "B"
    in 70..79 -> "C"
    else -> "F"
}

fun describe(x: Any): String = when (x) {
    is Int -> "정수 ${x + 1}"           // is 로 검사하면 그 안에서 Int 로 자동 변환 (스마트 캐스트)
    is String -> "문자열 길이 ${x.length}"
    is List<*> -> "목록 ${x.size}개"
    else -> "모르는 것"
}

fun main() {
    // 1) if 는 식: 값을 바로 담을 수 있어요
    val age = 17
    val type = if (age >= 19) "성인" else "청소년"
    println("1) $type")

    // 2) when
    println("2) 95점=${grade(95)}, 72점=${grade(72)}, 10점=${grade(10)}")
    println("2) ${describe(41)} / ${describe("코틀린")} / ${describe(listOf(1, 2))}")

    // 3) 인자 없는 when = if-else if 줄 정리
    val temp = 31
    val advice = when {
        temp >= 30 -> "에어컨 켜요"
        temp <= 0 -> "패딩 입어요"
        else -> "좋은 날씨"
    }
    println("3) $advice")

    // 4) 범위(range)
    for (i in 1..3) print("$i ")              // 1 2 3   (끝 포함)
    print("| ")
    for (i in 0 until 3) print("$i ")         // 0 1 2   (끝 미포함 — 인덱스 돌 때)
    print("| ")
    for (i in 10 downTo 1 step 3) print("$i ") // 10 7 4 1
    println()

    // 5) 목록 돌기
    val fruits = listOf("사과", "바나나", "포도")
    for (fruit in fruits) print("$fruit ")
    println()
    for ((index, fruit) in fruits.withIndex()) print("$index:$fruit ")  // 구조 분해
    println()

    // 6) while / do-while 은 자바와 같아요
    var n = 3
    while (n > 0) { print("카운트 $n "); n-- }
    println()

    // 7) 3의 배수 출력 — 자바식 vs 코틀린식
    println("7) " + (1..20).filter { it % 3 == 0 })
}
