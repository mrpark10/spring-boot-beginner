package com.example.demo.kotlinbasics

/*
 * ===== 코틀린 9장: 스코프 함수와 확장 =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt09ScopeFunctions
 *
 * let, apply, also, run, with — 이름이 비슷해서 헷갈리지만 딱 두 가지만 보면 돼요.
 *
 *   함수    | 안에서 객체를 부르는 이름 | 돌려주는 것      | 언제?
 *   let    | it                       | 람다의 마지막 값 | null 이 아닐 때만 실행  (?.let)
 *   apply  | this (생략 가능)          | 객체 자신        | 객체 만들고 값 채우기
 *   also   | it                       | 객체 자신        | 중간에 로그 찍기 등 "덤으로" 할 일
 *   run    | this                     | 람다의 마지막 값 | 객체로 계산해서 결과 내기
 *   with   | this                     | 람다의 마지막 값 | run 과 같은데 with(객체) { } 모양
 */

class Profile {
    var name: String = ""
    var school: String = ""
    var hobbies: MutableList<String> = mutableListOf()
}

// 확장 프로퍼티: 남의 클래스에 프로퍼티를 붙인 것처럼
val String.isKoreanPhone: Boolean
    get() = matches(Regex("010-\\d{4}-\\d{4}"))

// 확장 함수 + 제네릭: 어떤 목록이든 두 번째 값 (없으면 null)
fun <T> List<T>.secondOrNull(): T? = if (size >= 2) this[1] else null

fun main() {
    // apply: 만들고 채우기 → 객체를 돌려줘요
    val profile = Profile().apply {
        name = "철수"
        school = "대덕소마고"
        hobbies += "코딩"
    }
    println("apply) ${profile.name} ${profile.school} ${profile.hobbies}")

    // also: 덤으로 할 일 (로그 등) → 객체를 그대로 돌려줘요
    val numbers = mutableListOf(3, 1, 2)
        .also { println("also) 정렬 전: $it") }
        .apply { sort() }
    println("also) 정렬 후: $numbers")

    // let: null 이 아닐 때만 + 결과를 바꿔서 돌려주기
    val input: String? = "  kotlin  "
    val length = input?.let { it.trim().length } ?: 0
    println("let) $length")

    // run: 객체로 계산
    val summary = profile.run { "$name($school) 취미 ${hobbies.size}개" }
    println("run) $summary")

    // with
    val text = with(StringBuilder()) {
        append("가")
        append("나")
        toString()
    }
    println("with) $text")

    println("확장) ${"010-1234-5678".isKoreanPhone} ${"01012345678".isKoreanPhone}")
    println("확장) ${listOf("a", "b", "c").secondOrNull()} ${listOf(1).secondOrNull()}")

    // 💡 너무 많이 겹쳐 쓰면 오히려 읽기 어려워요. 한 줄에 하나 정도만!
}
