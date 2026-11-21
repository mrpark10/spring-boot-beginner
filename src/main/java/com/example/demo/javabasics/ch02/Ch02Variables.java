package com.example.demo.javabasics.ch02;

/**
 * 02장. 변수와 자료형
 */
public class Ch02Variables {

    public static void main(String[] args) {

        // 1. 변수 선언과 대입
        int age;          // 선언: int 상자 만들기
        age = 20;         // 대입: 상자에 20 넣기
        age = age + 1;    // "age 에 (age + 1) 을 넣어라" → 21
        System.out.println("나이: " + age);

        // 2. 자주 쓰는 자료형
        int price = 15000;
        long views = 3_000_000_000L;     // 21억이 넘으면 long + L
        double height = 175.5;
        boolean isAdult = age >= 20;
        char grade = 'A';
        String name = "홍길동";
        System.out.println(name + " / " + height + "cm / 성인: " + isAdult + " / 등급: " + grade);
        System.out.println("가격: " + price + ", 조회수: " + views);

        // 3. 오버플로 — int 의 최댓값을 넘으면 한 바퀴 돌아요
        int max = Integer.MAX_VALUE;
        System.out.println("int 최댓값: " + max);
        System.out.println("최댓값 + 1: " + (max + 1));   // 음수가 나와요!

        // 4. double 은 근사값이에요
        System.out.println("0.1 + 0.2 = " + (0.1 + 0.2));

        // 5. 형변환
        int small = 100;
        long big = small;            // 자동 (작은 → 큰)
        double d = small;            // 자동 → 100.0
        double pi = 3.99;
        int cut = (int) pi;          // 강제 (큰 → 작은), 반올림이 아니라 버림 → 3
        System.out.println(big + " / " + d + " / " + cut);

        // 6. 정수 나눗셈 함정
        int a = 7;
        int b = 2;
        System.out.println("7 / 2 = " + (a / b));                     // 3
        System.out.println("(double) 7 / 2 = " + ((double) a / b));   // 3.5

        // 7. 문자열 ↔ 숫자
        int parsed = Integer.parseInt("20");
        double parsedHeight = Double.parseDouble("175.5");
        String text = String.valueOf(2026);
        System.out.println(parsed + 1);          // 21 (숫자라서 더해짐)
        System.out.println(parsedHeight);
        System.out.println(text + 1);            // 20261 (문자열이라서 이어 붙여짐)

        // 8. var — 오른쪽을 보고 타입을 정해줘요
        var city = "서울";       // String
        var year = 2026;        // int
        System.out.println(city + " " + year);

        // 9. 상수
        final double TAX_RATE = 0.1;
        System.out.println("세금: " + (price * TAX_RATE));

        // 10. 텍스트 블록 — 여러 줄 문자열
        String json = """
                {
                  "name": "홍길동",
                  "age": 20
                }
                """;
        System.out.println(json);
    }
}
