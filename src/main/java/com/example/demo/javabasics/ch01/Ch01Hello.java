package com.example.demo.javabasics.ch01;

/**
 * 01장. 자바와 첫 프로그램
 * main 왼쪽의 초록 ▶ 버튼을 눌러 실행하세요. (스프링 서버는 켤 필요 없어요)
 */
public class Ch01Hello {

    // 프로그램은 항상 main 메서드부터 시작해요
    public static void main(String[] args) {

        // 1. 기본 출력 — println 은 출력하고 줄을 바꿔요
        System.out.println("안녕, 자바!");
        System.out.println("첫째 줄");
        System.out.println("둘째 줄");

        // 2. print 는 줄을 안 바꿔요
        System.out.print("줄바꿈 ");
        System.out.print("없이 ");
        System.out.println("이어짐");

        // 3. 숫자와 글자의 + 는 다르게 동작해요
        System.out.println(10 + 20);       // 30   (숫자 덧셈)
        System.out.println("10" + "20");   // 1020 (글자 이어 붙이기)
        System.out.println("합계: " + 30); // 합계: 30
        System.out.println(1 + 2 + "3");   // 33   (왼쪽부터 계산: 3 + "3")
        System.out.println("1" + 2 + 3);   // 123  ("12" + 3)

        // 4. printf — 서식에 맞춰 출력 (%s 글자, %d 정수, %.2f 소수점 2자리, %n 줄바꿈)
        System.out.printf("이름: %s, 나이: %d살%n", "철수", 20);
        System.out.printf("원주율: %.2f%n", 3.14159);

        // 5. 특수 문자
        System.out.println("그가 말했다: \"안녕\"");
        System.out.println("이름\t나이");
        System.out.println("철수\t20");

        /*
         * 6. 에러를 직접 보고 싶다면 아래 줄의 // 를 지우고 실행해보세요.
         *    빨간 글씨의 "(Ch01Hello.java:줄번호)" 를 클릭하면 그 줄로 이동해요.
         */
        // System.out.println(10 / 0);
    }
}
