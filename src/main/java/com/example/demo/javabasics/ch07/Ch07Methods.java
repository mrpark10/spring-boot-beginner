package com.example.demo.javabasics.ch07;

/**
 * 07장. 메서드
 * static 은 "main 에서 객체 없이 바로 부르려고" 붙였어요. (10장에서 자세히)
 */
public class Ch07Methods {

    public static void main(String[] args) {

        // 1. 반환값이 있는 메서드
        int sum = add(3, 5);
        System.out.println("add(3, 5) = " + sum);
        System.out.println("average = " + average(90, 85, 77));

        // 2. void 메서드
        printLine();
        greet("철수", 20);
        printLine();

        // 3. return 을 여러 곳에 (조건에 따라 일찍 끝내기)
        System.out.println("95점 → " + grade(95));
        System.out.println("150점 → " + grade(150));
        withdraw(1000, 5000);

        // 4. 오버로딩 — 넘긴 값을 보고 자바가 골라요
        System.out.println(add(1, 2));
        System.out.println(add(1, 2, 3));
        System.out.println(add(1.5, 2.5));

        // 5. 값 전달 — 기본 타입은 복사본, 배열은 주소가 넘어가요
        int x = 5;
        addTen(x);
        System.out.println("addTen 후 x = " + x + " (원본 그대로)");

        int[] nums = {1, 2, 3};
        setFirst(nums);
        System.out.println("setFirst 후 nums[0] = " + nums[0] + " (원본이 바뀜)");

        // 6. 소수 찾기
        System.out.print("1~50 소수: ");
        for (int i = 1; i <= 50; i++) {
            if (isPrime(i)) {
                System.out.print(i + " ");
            }
        }
        System.out.println();

        // 7. 배열 평균 + 빈 배열 처리
        System.out.println("평균: " + average(new int[]{3, 8, 1, 9, 4}));
        System.out.println("빈 배열 평균: " + average(new int[]{}));

        // 8. 재귀
        System.out.println("5! = " + factorial(5));
    }

    static int add(int a, int b) {
        return a + b;
    }

    static int add(int a, int b, int c) {
        return a + b + c;
    }

    static double add(double a, double b) {
        return a + b;
    }

    static double average(int a, int b, int c) {
        return (a + b + c) / 3.0;
    }

    static double average(int[] arr) {
        if (arr.length == 0) {
            return 0.0;
        }
        int total = 0;
        for (int n : arr) {
            total += n;
        }
        return (double) total / arr.length;
    }

    static void printLine() {
        System.out.println("====================");
    }

    static void greet(String name, int age) {
        System.out.println(name + "님(" + age + "세) 안녕하세요!");
    }

    static String grade(int score) {
        if (score < 0 || score > 100) {
            return "잘못된 점수";
        }
        if (score >= 90) {
            return "A";
        }
        if (score >= 80) {
            return "B";
        }
        return "C";
    }

    static void withdraw(int balance, int amount) {
        if (amount > balance) {
            System.out.println("잔액 부족 (잔액 " + balance + ", 요청 " + amount + ")");
            return;
        }
        System.out.println("출금 완료");
    }

    static void addTen(int n) {
        n = n + 10;
    }

    static void setFirst(int[] arr) {
        arr[0] = 100;
    }

    static boolean isPrime(int n) {
        if (n < 2) {
            return false;
        }
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }

    static int factorial(int n) {
        if (n <= 1) {
            return 1;
        }
        return n * factorial(n - 1);
    }
}
