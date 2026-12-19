package com.example.demo.kotlinbasics

/*
 * ===== 코틀린 1장: 첫 코틀린 프로그램 =====
 *
 * ▶ 실행: ./gradlew -q runKt -Pdemo=Kt01Hello
 *   (IntelliJ: fun main 왼쪽 ▶ 클릭)
 *
 * 자바와 비교해 보세요.
 *   자바                                        코틀린
 *   public class Hello {                        fun main() {
 *       public static void main(String[] a) {       println("안녕")
 *           System.out.println("안녕");          }
 *       }
 *   }
 *
 *   - 클래스로 감싸지 않아도 돼요 (파일 맨 바깥에 함수를 바로 쓸 수 있어요 = 최상위 함수)
 *   - 세미콜론(;) 이 필요 없어요
 *   - System.out.println → println
 */
fun main() {
    println("안녕, 코틀린!")

    val name = "철수"      // 변하지 않는 값 (자바의 final)
    var age = 17          // 바꿀 수 있는 값
    age += 1

    // 문자열 템플릿: "$변수" 또는 "${식}" — 자바의 "이름: " + name 보다 훨씬 읽기 쉬워요
    println("이름: $name, 나이: $age")
    println("내년엔 ${age + 1}살")

    // 코틀린도 결국 JVM 바이트코드(.class)가 돼요. 그래서 자바 라이브러리를 그대로 쓸 수 있어요.
    val today = java.time.LocalDate.now()
    println("오늘은 ${today.dayOfWeek} (자바의 LocalDate 를 그대로 썼어요)")
}
