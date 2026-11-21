package com.example.demo.javabasics.ch05;

/**
 * 05장. 반복문
 */
public class Ch05Loops {

    public static void main(String[] args) {

        // 1. for — 1 부터 100 까지 합
        int sum = 0;                       // 누적 변수는 반복문 밖에!
        for (int i = 1; i <= 100; i++) {
            sum += i;
        }
        System.out.println("1~100 합: " + sum);

        // 2. 여러 가지 for
        System.out.print("거꾸로: ");
        for (int i = 5; i >= 1; i--) {
            System.out.print(i + " ");
        }
        System.out.println();

        System.out.print("2씩: ");
        for (int i = 0; i <= 10; i += 2) {
            System.out.print(i + " ");
        }
        System.out.println();

        // 3. while — 몇 번 반복할지 모를 때
        int money = 10000;
        int day = 0;
        while (money > 0) {
            money -= 3000;
            day++;
        }
        System.out.println(day + "일 만에 용돈을 다 씀 (남은 돈: " + money + ")");

        // 4. do-while — 조건이 거짓이어도 한 번은 실행
        int n = 100;
        do {
            System.out.println("do-while: 한 번은 실행돼요");
        } while (n < 10);

        // 5. break 와 continue
        System.out.print("break: ");
        for (int i = 1; i <= 10; i++) {
            if (i == 5) {
                break;
            }
            System.out.print(i + " ");
        }
        System.out.println();

        System.out.print("continue (홀수만): ");
        for (int i = 1; i <= 10; i++) {
            if (i % 2 == 0) {
                continue;
            }
            System.out.print(i + " ");
        }
        System.out.println();

        // 6. 중첩 반복 — 구구단 2~3단
        for (int dan = 2; dan <= 3; dan++) {
            for (int i = 1; i <= 3; i++) {
                System.out.println(dan + " x " + i + " = " + (dan * i));
            }
        }

        // 7. 별 찍기
        for (int i = 1; i <= 4; i++) {
            for (int j = 1; j <= i; j++) {
                System.out.print("*");
            }
            System.out.println();
        }

        // 8. 오른쪽 정렬 별 찍기 — repeat 사용
        for (int i = 1; i <= 4; i++) {
            System.out.println(" ".repeat(4 - i) + "*".repeat(i));
        }

        // 9. 라벨로 바깥 반복문까지 탈출
        outer:
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                if (i * j == 6) {
                    System.out.println("i * j == 6 인 첫 조합: " + i + ", " + j);
                    break outer;
                }
            }
        }

        // 10. FizzBuzz
        for (int i = 1; i <= 15; i++) {
            if (i % 15 == 0) {
                System.out.print("FizzBuzz ");
            } else if (i % 3 == 0) {
                System.out.print("Fizz ");
            } else if (i % 5 == 0) {
                System.out.print("Buzz ");
            } else {
                System.out.print(i + " ");
            }
        }
        System.out.println();

        // 11. 향상된 for (미리보기)
        String[] fruits = {"사과", "바나나", "포도"};
        for (String fruit : fruits) {
            System.out.println("과일: " + fruit);
        }
    }
}
