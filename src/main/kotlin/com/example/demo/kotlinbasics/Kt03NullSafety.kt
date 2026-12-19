package com.example.demo.kotlinbasics

/*
 * ===== 코틀린 3장: null 안전 — 코틀린을 쓰는 가장 큰 이유 =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt03NullSafety
 *
 * 자바에서 제일 많이 보는 에러: NullPointerException 💥
 * 코틀린은 "null 이 될 수 있는지" 를 타입에 적게 해서, 실행하기 전에(컴파일 때) 막아요.
 *
 *   String   → 절대 null 아님
 *   String?  → null 일 수도 있음 (물음표 = "없을 수도 있어요")
 */

data class Student(val name: String, val phone: String?)   // 전화번호는 없을 수도

fun findStudent(name: String): Student? =                  // 못 찾으면 null
    listOf(Student("철수", "010-1111-2222"), Student("영희", null)).find { it.name == name }

fun main() {
    // 1) null 을 넣을 수 있나?
    val a: String = "안녕"
    // val b: String = null          // ❌ 컴파일 에러
    val c: String? = null            // ⭕
    println("1) $a, $c")

    // 2) String? 는 바로 못 써요
    // println(c.length)             // ❌ 컴파일 에러: c 가 null 일 수 있어요
    if (c != null) {
        println(c.length)            // ⭕ if 로 검사하면 그 안에서는 String 으로 취급 (스마트 캐스트)
    }

    // 3) ?. 안전 호출: null 이면 그냥 null
    val student = findStudent("영희")
    println("3) 전화번호 길이: ${student?.phone?.length}")      // null (에러 안 남!)

    // 4) ?: 엘비스 연산자: null 이면 오른쪽 값
    val phone = student?.phone ?: "번호 없음"
    println("4) $phone")

    // 5) ?: 뒤에 return / throw 도 쓸 수 있어요 — 스프링에서 엄청 자주 써요
    fun phoneOf(name: String): String {
        val s = findStudent(name) ?: throw IllegalArgumentException("$name 학생이 없어요")
        return s.phone ?: "번호 없음"
    }
    println("5) ${phoneOf("철수")}")
    println("5) " + runCatching { phoneOf("민수") }.exceptionOrNull()?.message)

    // 6) !! : "절대 null 아니에요, 내가 책임질게요" — null 이면 NPE 💥  (되도록 쓰지 마세요)
    val sure = findStudent("철수")!!.name
    println("6) $sure")

    // 7) let: null 이 아닐 때만 실행
    findStudent("철수")?.phone?.let { println("7) 문자 보내기 → $it") }
    findStudent("영희")?.phone?.let { println("7) 이건 실행 안 돼요") }

    // 8) 자바 Optional 과 비교
    //    자바:   repo.findById(id).map(Book::getTitle).orElse("없음")
    //    코틀린: repo.findByIdOrNull(id)?.title ?: "없음"
    val names = listOf("10", "abc", "7").map { it.toIntOrNull() }   // [10, null, 7]
    println("8) $names → null 빼기: ${names.filterNotNull()}")
}
