package com.example.demo.homework.kt

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Tag
import org.junit.jupiter.api.Test

@Tag("homework")
@DisplayName("코틀린 과제")
class KotlinHomeworkGrader {

    private val scores = listOf(
        StudentScore("철수", 1, 90),
        StudentScore("영희", 1, 80),
        StudentScore("민수", 2, 90),
        StudentScore("하늘", 2, 50),
        StudentScore("가람", 2, 71),
    )

    @Test
    @DisplayName("1번: fizzBuzz")
    fun fizzBuzz() {
        assertThat((1..15).map(::fizzBuzz)).containsExactly(
            "1", "2", "Fizz", "4", "Buzz", "Fizz", "7", "8", "Fizz", "Buzz", "11", "Fizz", "13", "14", "FizzBuzz",
        )
    }

    @Test
    @DisplayName("2번: 전화번호 가리기")
    fun maskPhone() {
        assertThat(maskPhone("010-1234-5678")).isEqualTo("010-****-5678")
        assertThat(maskPhone(null)).isEqualTo("번호 없음")
        assertThat(maskPhone("01012345678")).isEqualTo("형식 오류")
    }

    @Test
    @DisplayName("3번: 점수 높은 순 n명 (같으면 이름순)")
    fun topStudents() {
        assertThat(topStudents(scores, 3)).containsExactly("민수", "철수", "영희")
        assertThat(topStudents(scores, 10)).hasSize(5)
    }

    @Test
    @DisplayName("4번: 반별 평균")
    fun averageByClass() {
        assertThat(averageByClass(scores)).isEqualTo(mapOf(1 to 85, 2 to 70))
    }

    @Test
    @DisplayName("5번: sealed + when")
    fun describePayment() {
        assertThat(describePayment(PaymentResult.Success(15000))).isEqualTo("15000원 결제 완료")
        assertThat(describePayment(PaymentResult.Failed("잔액 부족"))).isEqualTo("결제 실패: 잔액 부족")
        assertThat(describePayment(PaymentResult.Pending)).isEqualTo("결제 대기 중")
    }

    @Test
    @DisplayName("6번: 확장 함수 isValidEmail")
    fun isValidEmail() {
        assertThat("a@b.com".isValidEmail()).isTrue()
        assertThat("chulsoo@example.co.kr".isValidEmail()).isTrue()
        assertThat("ab.com".isValidEmail()).isFalse()
        assertThat("a@b".isValidEmail()).isFalse()
        assertThat("@b.com".isValidEmail()).isFalse()
        assertThat("a@@b.com".isValidEmail()).isFalse()
        assertThat("a@b.".isValidEmail()).isFalse()
    }

    @Test
    @DisplayName("7번: 장바구니 클래스")
    fun cart() {
        val cart = Cart()
        assertThat(cart.summary()).isEqualTo("비어 있음")
        cart.add("우유")
        cart.add("사과", 2)
        cart.add("우유", 2)
        assertThat(cart.totalCount).isEqualTo(5)
        assertThat(cart.summary()).isEqualTo("사과x2, 우유x3")
        assertThatThrownBy { cart.add("빵", 0) }.isInstanceOf(IllegalArgumentException::class.java)
    }
}
