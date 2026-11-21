package com.example.demo.javabasics.ch03;

/**
 * 03장. 연산자
 */
public class Ch03Operators {

    public static void main(String[] args) {

        // 1. 산술 연산자
        System.out.println("7 + 2 = " + (7 + 2));
        System.out.println("7 / 2 = " + (7 / 2));   // 몫만 → 3
        System.out.println("7 % 2 = " + (7 % 2));   // 나머지 → 1

        // 2. 나머지 활용
        int n = 1234;
        System.out.println(n + " 은 짝수? " + (n % 2 == 0));
        System.out.println(n + " 의 끝자리: " + (n % 10));
        int minutes = 150;
        System.out.println(minutes + "분 = " + (minutes / 60) + "시간 " + (minutes % 60) + "분");

        // 3. 대입 연산자
        int score = 10;
        score += 5;    // 15
        score *= 2;    // 30
        score %= 7;    // 2
        System.out.println("score = " + score);

        // 4. 증감 연산자 — 앞/뒤 차이
        int a = 5;
        int b = a++;   // b 에 5 를 넣고 a 는 6
        int c = 5;
        int d = ++c;   // c 를 6 으로 만들고 d 에 6
        System.out.println("a=" + a + ", b=" + b + ", c=" + c + ", d=" + d);

        // 5. 비교 연산자 → 결과는 boolean
        int age = 20;
        boolean isAdult = age >= 19;
        System.out.println("성인? " + isAdult);

        // 6. 논리 연산자 — 놀이기구 탑승 조건
        int height = 145;
        int kidAge = 10;
        boolean withParent = true;
        boolean canRide = height >= 140 && (kidAge >= 12 || withParent);
        System.out.println("탑승 가능? " + canRide);

        // 7. 단축 평가 — null 체크를 앞에 두면 안전해요
        String name = null;
        boolean hasName = name != null && name.length() > 0;   // 앞이 false 라 뒤는 실행 안 됨
        System.out.println("이름 있음? " + hasName);

        // 8. 삼항 연산자
        String type = age >= 19 ? "성인" : "미성년자";
        int max = 10 > 20 ? 10 : 20;
        System.out.println(type + ", 큰 값: " + max);

        // 9. 문자열 연결 주의
        System.out.println("합: " + 10 + 20);     // 합: 1020
        System.out.println("합: " + (10 + 20));   // 합: 30

        // 10. 우선순위
        System.out.println(2 + 3 * 4);     // 14
        System.out.println((2 + 3) * 4);   // 20

        // 11. Math
        System.out.println("max=" + Math.max(10, 20) + ", abs=" + Math.abs(-5)
                + ", pow=" + Math.pow(2, 10) + ", round=" + Math.round(3.5));
        int dice = (int) (Math.random() * 6) + 1;
        System.out.println("주사위: " + dice);

        // 12. 페이지 수 계산 (올림)
        int total = 47;
        int size = 10;
        System.out.println("전체 페이지: " + ((total + size - 1) / size));
    }
}
