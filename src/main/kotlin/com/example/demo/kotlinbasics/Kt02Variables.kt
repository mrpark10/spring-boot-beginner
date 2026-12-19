package com.example.demo.kotlinbasics

/*
 * ===== 코틀린 2장: 변수와 타입 =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt02Variables
 */
fun main() {
    // 1) val vs var
    val school = "대덕소프트웨어마이스터고"   // val = value. 한 번 넣으면 못 바꿔요 (기본으로 이걸 써요!)
    var score = 80                          // var = variable. 바꿀 수 있어요
    score = 95
    // school = "다른 학교"                  // ❌ 컴파일 에러: Val cannot be reassigned
    println("1) $school / 점수 $score")

    // 2) 타입 추론: 오른쪽 값을 보고 타입을 알아서 정해요
    val count = 10          // Int
    val pi = 3.14           // Double
    val ok = true           // Boolean
    val letter = 'A'        // Char
    val big = 10_000_000_000L  // Long (밑줄은 읽기 편하라고 넣는 것, 값엔 영향 없음)
    println("2) ${count::class.simpleName} ${pi::class.simpleName} ${ok::class.simpleName} ${letter::class.simpleName} ${big::class.simpleName}")

    // 3) 타입을 직접 적을 수도 있어요 — 이름: 타입
    val price: Int = 15000
    val title: String = "코틀린 인 액션"
    println("3) $title $price 원")

    // 4) 자바의 int / Integer 구분이 없어요. 전부 Int 하나! (필요하면 코틀린이 알아서 바꿔요)
    //    대신 자동 형변환이 없어요. Int → Long 은 직접 바꿔야 해요
    val small: Int = 100
    val large: Long = small.toLong()   // val large: Long = small  ❌ 에러
    println("4) ${large + 1}")

    // 5) 문자열
    val first = "Kotlin"
    println("5) 길이=${first.length}, 대문자=${first.uppercase()}, 3글자=${first.take(3)}")
    // 여러 줄 문자열 (""" """) + trimIndent 로 앞 공백 정리
    val json = """
        {
          "title": "$title",
          "price": $price
        }
    """.trimIndent()
    println(json)

    // 6) == 는 값 비교 (자바의 equals), === 는 같은 객체인지 비교 (자바의 ==)
    val a = "hello"
    val b = StringBuilder("hel").append("lo").toString()
    println("6) a == b: ${a == b}, a === b: ${a === b}")   // true, false

    // 7) 숫자 변환
    val text = "42"
    val number = text.toInt()            // 실패하면 예외
    val safe = "abc".toIntOrNull()       // 실패하면 null (3장에서 자세히)
    println("7) ${number + 1}, $safe")
}
