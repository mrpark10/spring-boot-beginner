package com.example.demo.kotlinbasics

import com.example.demo.lesson7.ErrorResponse
import java.time.LocalDate
import java.util.ArrayList

/*
 * ===== 코틀린 13장: 자바와 함께 쓰기 =====
 * ▶ ./gradlew -q runKt -Pdemo=Kt13JavaInterop
 *
 * 코틀린과 자바는 한 프로젝트에 섞어 쓸 수 있어요. (이 프로젝트가 바로 그래요!)
 *   src/main/java   ← 자바 (1~13강)
 *   src/main/kotlin ← 코틀린 (이 과정)
 */

// 자바에서 부르기 쉽게 해 주는 표시들
object PriceUtil {
    @JvmStatic                              // 자바에서 PriceUtil.discount(...) 로 (INSTANCE 없이)
    fun discount(price: Int, percent: Int = 10) = price * (100 - percent) / 100

    @JvmOverloads                           // 자바용 오버로드를 자동 생성 (기본값 매개변수는 자바가 모르니까)
    fun format(price: Int, unit: String = "원") = "%,d%s".format(price, unit)
}

fun main() {
    // 1) 자바 클래스를 그대로
    val list = ArrayList<String>()           // 자바의 java.util.ArrayList
    list.add("자바")
    list.add("코틀린")
    println("1) $list")

    // 2) getter/setter 는 프로퍼티처럼
    val date = LocalDate.of(2026, 12, 1)
    println("2) ${date.year}년 ${date.monthValue}월 (getYear() → year)")

    // 3) 우리 프로젝트의 자바 코드(7강 ErrorResponse record)도 바로 써요
    val error = ErrorResponse.of("NOT_FOUND", "책이 없어요")
    println("3) ${error.code()} / ${error.message()}")   // record 는 code() 메서드 그대로

    // 4) 플랫폼 타입: 자바가 돌려준 값은 null 인지 코틀린이 몰라요 → 타입을 직접 정해 주는 게 안전
    val property: String? = System.getProperty("없는.설정")   // 자바 메서드 → String? 로 받기
    println("4) ${property ?: "설정 없음"}")

    println("5) ${PriceUtil.discount(10000)} / ${PriceUtil.format(1234567)}")

    // ⚠️ 주의: 자바의 Lombok(@Getter) 코드는 코틀린에서 안 보여요!
    //    코틀린이 먼저 컴파일되는데, Lombok 은 그 뒤 자바 컴파일 때 getter 를 만들거든요.
    //    그래서 이 과정의 코틀린 코드는 Lombok 클래스를 쓰지 않아요. (record 나 직접 만든 getter 는 OK)
}
