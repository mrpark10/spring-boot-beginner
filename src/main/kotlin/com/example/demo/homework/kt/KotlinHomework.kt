package com.example.demo.homework.kt

/*
 * ===== 코틀린 과제 =====  (코틀린/ 각 장 연습문제)
 *
 * 각 함수의 TODO("...") 를 지우고 직접 채우세요. TODO() 는 "아직 안 만들었어요" 에러를 던지는 코틀린 함수예요.
 * Spring 문제(8번)는 KtHomeworkController.kt 에 있어요.
 *
 * ▶ 채점: ./gradlew homework -Phw=kotlin
 *
 * 1번~7번: 아래 함수들
 * 9번. (글로 답하기) val 과 var 의 차이, String 과 String? 의 차이를 한 줄씩.
 *      답:
 */

/** 1번 (5장) 3의 배수면 "Fizz", 5의 배수면 "Buzz", 둘 다면 "FizzBuzz", 아니면 숫자 그대로. when 으로! */
fun fizzBuzz(n: Int): String = TODO("1번")

/**
 * 2번 (3장) 전화번호 가운데를 가리기
 *   "010-1234-5678" → "010-****-5678",  null → "번호 없음",  모양이 다르면("01012345678") → "형식 오류"
 *   (힌트: ?: 엘비스, split("-"))
 */
fun maskPhone(phone: String?): String = TODO("2번")

/** 3·4번에서 쓰는 data class */
data class StudentScore(val name: String, val classNo: Int, val score: Int)

/**
 * 3번 (7장) 점수 높은 순으로 n 명의 이름. 점수가 같으면 이름 가나다순.
 *   (힌트: sortedWith(compareByDescending<StudentScore> { it.score }.thenBy { it.name }))
 */
fun topStudents(scores: List<StudentScore>, n: Int): List<String> = TODO("3번")

/** 4번 (7장) 반(classNo)별 평균 점수 (소수점 버림 Int). 예) {1=85, 2=70}  (힌트: groupBy, average) */
fun averageByClass(scores: List<StudentScore>): Map<Int, Int> = TODO("4번")

/** 5번 (8장) 결제 결과 — sealed interface 는 미리 만들어 뒀어요 */
sealed interface PaymentResult {
    data class Success(val amount: Int) : PaymentResult
    data class Failed(val reason: String) : PaymentResult
    data object Pending : PaymentResult
}

/**
 * 5번 (8장) when 으로 메시지 만들기 (else 없이!)
 *   Success(15000) → "15000원 결제 완료",  Failed("잔액 부족") → "결제 실패: 잔액 부족",  Pending → "결제 대기 중"
 */
fun describePayment(result: PaymentResult): String = TODO("5번")

/**
 * 6번 (4·9장) 확장 함수: 이메일 모양인지  ("a@b.com" → true, "ab.com" → false, "a@b" → false, "@b.com" → false)
 *   규칙: @ 가 딱 1개, @ 앞이 1글자 이상, @ 뒤에 점(.)이 있고 점 뒤에 1글자 이상
 */
fun String.isValidEmail(): Boolean = TODO("6번")

/** 7번 (6장) 장바구니 — 클래스를 완성하세요 */
class Cart {
    private val items = mutableMapOf<String, Int>()   // 상품 이름 → 개수

    /** 담기: 같은 상품이면 개수를 더해요. count 가 0 이하면 IllegalArgumentException (힌트: require) */
    fun add(name: String, count: Int = 1): Unit = TODO("7번")

    /** 총 개수 */
    val totalCount: Int
        get() = TODO("7번")

    /** 상품 이름 가나다순으로 "사과x2, 우유x1" 모양 (비었으면 "비어 있음") */
    fun summary(): String = TODO("7번")
}
